package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.compat.nativewindows.XyMachines.Action;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import tv.soaryn.xycraft.core.XyCore;
import tv.soaryn.xycraft.core.ui.slots.GhostSlot;
import tv.soaryn.xycraft.core.network.NetworkHandler;
import tv.soaryn.xycraft.core.network.Packet;
import tv.soaryn.xycraft.core.network.packets.SBGhostSlotClickPacket;
import tv.soaryn.xycraft.core.network.packets.SBGhostSlotScrollPacket;
import tv.soaryn.xycraft.core.network.packets.SBGhostSlotSetPacket;
import tv.soaryn.xycraft.core.network.packets.SBMenuComponentMessagePacket;

/** Invoke the publisher's handlers while the authorized menu owns the desktop cursor. */
record XyWire(ServerPlayer player) implements Packet.ServerBound.Context {
    @Override public NetworkHandler networkHandler() { return XyCore.Network; }
    @Override public void enqueueMainThread(Runnable action) { action.run(); }
    @Override public IPayloadContext source() {
        throw new UnsupportedOperationException("No native network event in a desktop menu");
    }

    static void register(String name, MenuType<AbstractContainerMenu> type) {
        if (!name.equals("fabricator")) return;
        for (Action action : Action.values()) {
            DesktopServerApi.registerNativePayload(type, ResourceLocation.fromNamespaceAndPath("xycraft_core", action.id),
                    c -> XyMachines.receive(c, action));
        }
    }

    static Runnable decode(DesktopServerPayloadContext<AbstractContainerMenu> c, FriendlyByteBuf bytes, Action action) {
        var data = new RegistryFriendlyByteBuf(bytes, c.player().registryAccess());
        Packet.ServerBound packet;
        int slot;
        switch (action) {
            case MODE -> {
                var mode = SBMenuComponentMessagePacket.SerDes.deserialize(data);
                if (!XyMachines.validMode(mode.component(), mode.data())) return null;
                return () -> mode.handle(new XyWire(c.player()));
            }
            case CLICK -> {
                var click = SBGhostSlotClickPacket.SerDes.deserialize(data);
                slot = click.slot();
                packet = click;
            }
            case SET -> {
                var set = SBGhostSlotSetPacket.SerDes.deserialize(data);
                slot = set.slot();
                packet = set;
            }
            case SCROLL -> {
                var scroll = SBGhostSlotScrollPacket.SerDes.deserialize(data);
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
