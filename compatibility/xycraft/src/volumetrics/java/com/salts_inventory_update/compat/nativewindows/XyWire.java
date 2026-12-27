package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler.Ordered;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.compat.nativewindows.XyMachines.Action;
import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import tv.soaryn.xycraft.core.XyCore;
import tv.soaryn.xycraft.machines.content.recipes.producers.oretap.OreTapRecipe;
import tv.soaryn.xycraft.machines.gui.OreTapMenu;
import tv.soaryn.xycraft.machines.gui.OreTapRecipeSelectionMenu;
import tv.soaryn.xycraft.core.ui.slots.GhostSlot;
import tv.soaryn.volumetrics.network.NetworkHandler;
import tv.soaryn.volumetrics.network.Packet;
import tv.soaryn.xycraft.core.network.SBGhostSlotClickPacket;
import tv.soaryn.xycraft.core.network.SBGhostSlotScrollPacket;
import tv.soaryn.xycraft.core.network.SBGhostSlotSetPacket;
import tv.soaryn.xycraft.core.network.SBMenuComponentMessagePacket;

/** Invoke the publisher's handlers while the authorized menu owns the desktop cursor. */
record XyWire(ServerPlayer player) implements Packet.ServerBound.Context {
    @Override public NetworkHandler networkHandler() { return XyCore.Network; }
    @Override public void enqueueMainThread(Runnable action) { action.run(); }
    @Override public IPayloadContext source() {
        throw new UnsupportedOperationException("No native network event in a desktop menu");
    }

    static void register(String name, MenuType<AbstractContainerMenu> type) {
        if (name.equals("ore_tap") || name.equals("ore_tap_recipe_selection")) {
            DesktopServerApi.registerNativePayload(type, Identifier.fromNamespaceAndPath("xycraft_core", Action.MODE.id),
                    (Ordered<AbstractContainerMenu>) XyWire::oreTap);
            return;
        }
        if (!name.equals("fabricator")) return;
        for (Action action : Action.values()) {
            DesktopServerApi.registerNativePayload(type, Identifier.fromNamespaceAndPath("xycraft_core", action.id),
                    c -> XyMachines.receive(c, action));
        }
    }

    private static void oreTap(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || !context.carriedStack().isEmpty() || player.isSpectator()
                || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu || !menu.stillValid(player)) return;
        var packet = DesktopPayloadCodecs.decode(player.registryAccess(), SBMenuComponentMessagePacket.streamCodec,
                context.data());
        if (menu instanceof OreTapRecipeSelectionMenu selection) {
            if (packet.component() != 1 || !available(player, selection, packet.data())) return;
        } else if (!(menu instanceof OreTapMenu) || (packet.component() != 1 && packet.component() != 2)
                || packet.data().length != 0) return;
        DesktopSessions.withSessionTransition(player, context.sessionId(), () -> packet.handle(new XyWire(player)));
    }

    private static boolean available(ServerPlayer player, OreTapRecipeSelectionMenu menu, byte[] data) {
        // DrawableRecipeList sends the backing array, including unwritten zero padding.
        var buffer = Unpooled.wrappedBuffer(data);
        try {
            var key = ResourceKey.streamCodec(Registries.RECIPE).decode(buffer);
            while (buffer.isReadable()) if (buffer.readByte() != 0) return false;
            if (!menu.recipes().contains(key)) return false;
            var holder = player.level().recipeAccess().byKey(key).orElse(null);
            return holder != null && holder.value() instanceof OreTapRecipe recipe
                    && (recipe.requiredStage() == null || recipe.requiredStage().test(player));
        } finally {
            buffer.release();
        }
    }

    static Runnable decode(DesktopServerPayloadContext<AbstractContainerMenu> c, FriendlyByteBuf bytes, Action action) {
        var data = new RegistryFriendlyByteBuf(bytes, c.player().registryAccess());
        Packet.ServerBound packet;
        int slot;
        switch (action) {
            case MODE -> {
                var mode = SBMenuComponentMessagePacket.streamCodec.decode(data);
                if (!XyMachines.validMode(mode.component(), mode.data())) return null;
                return () -> mode.handle(new XyWire(c.player()));
            }
            case CLICK -> {
                var click = SBGhostSlotClickPacket.streamCodec.decode(data);
                slot = click.slot();
                packet = click;
            }
            case SET -> {
                var set = SBGhostSlotSetPacket.streamCodec.decode(data);
                slot = set.slot();
                packet = set;
            }
            case SCROLL -> {
                var scroll = SBGhostSlotScrollPacket.streamCodec.decode(data);
                slot = scroll.slot();
                packet = scroll;
            }
            default -> throw new AssertionError(action);
        }
        if (slot < 0 || slot >= c.menu().slots.size()
                || !(c.menu().getSlot(slot) instanceof GhostSlot ghost)
                || ghost.isLocked() || !ghost.isActive()) return null;
        return () -> packet.handle(new XyWire(c.player()));
    }
}
