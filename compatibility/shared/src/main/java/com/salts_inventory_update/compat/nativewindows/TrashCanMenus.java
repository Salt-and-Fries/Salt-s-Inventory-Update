package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Block-owned Trash Cans controls. Only the original menu can tell a disposal
 * click from a sample edit, a battery transfer or a request to undo deletion. */
enum TrashCanMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void>, DesktopMenuBindings.SlotAccess {
    ITEM("Item", 1, 10, 10),
    LIQUID("Liquid", 1, 10, -1),
    ENERGY("Energy", 0, 0, -1),
    ULTIMATE("Ultimate", 3, 21, 21);

    static final String MOD = "trashcans";
    private static final String ROOT = "com.supermartijn642.trashcans.";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();
    final String path;
    private final String menuClass;
    private final int firstSample;
    private final int endSample;
    final int recovery;

    TrashCanMenus(String kind, int firstSample, int endSample, int recovery) {
        path = kind.toLowerCase(Locale.ROOT) + "_trash_can";
        menuClass = ROOT + "screen." + kind + "TrashCanContainer";
        this.firstSample = firstSample;
        this.endSample = endSample;
        this.recovery = recovery;
    }

    String id() { return MOD + ":" + path + "_container"; }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu.getClass().getName().equals(menuClass);
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
        return slot.index >= firstSample && slot.index < endSample;
    }

    @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        if (recovery < 0) return;
        // The publisher initially hides the six history cells on both sides.
        // Only the client widget ever expands. The server must independently
        // honor its own retrieveDeletedItems setting, captured by mayPickup.
        for (int i = recovery; i < recovery + 6; i++) {
            var slot = context.menu().getSlot(i);
            if (slot.mayPickup(context.player())) {
                var cell = ForeignMenuAccess.invoke(slot, "getCustomSlot");
                ForeignMenuAccess.invoke(cell, "setActive", new Class<?>[]{boolean.class}, true);
            }
        }
    }

    static synchronized void bind(BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>> register,
            BiFunction<byte[], ServerPlayer, FriendlyByteBuf> buffers) {
        try {
            var channel = new CoreLibChannel(ROOT + "TrashCans");
            for (var panel : values()) {
                var type = NativeMenuSupport.type(panel.id());
                if (type == null || !REGISTERED.add(type)) continue;
                var actions = panel.actions(channel);
                NativeMenuSupport.bindNative(type, true, panel, null);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
                DesktopServerApi.registerWindow(type, panel);
                register.accept(type, context -> panel.handle(context, channel, actions, buffers));
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot bind Trash Cans controls", error);
        }
    }

    private Map<Integer, Action> actions(CoreLibChannel channel) throws ReflectiveOperationException {
        var map = new HashMap<Integer, Action>();
        if (this == ITEM || this == ULTIMATE) {
            allow(map, channel, "ToggleItemWhitelist");
            allow(map, channel, "ChangeItemFilter");
        }
        if (this == LIQUID || this == ULTIMATE) {
            allow(map, channel, "ToggleLiquidWhitelist");
            allow(map, channel, "ChangeLiquidFilter");
        }
        if (this == ENERGY || this == ULTIMATE) {
            allow(map, channel, "ToggleEnergyLimit");
            allow(map, channel, "ChangeEnergyLimit");
        }
        return Map.copyOf(map);
    }

    private record Action(Constructor<?> create, Method read) { }

    private static void allow(Map<Integer, Action> map, CoreLibChannel channel, String name)
            throws ReflectiveOperationException {
        var packet = Class.forName(ROOT + "packet.Packet" + name);
        map.put(channel.index(packet), new Action(packet.getConstructor(), packet.getMethod("read", FriendlyByteBuf.class)));
    }

    private void handle(DesktopServerPayloadContext<AbstractContainerMenu> context, CoreLibChannel channel,
                        Map<Integer, Action> actions, BiFunction<byte[], ServerPlayer, FriendlyByteBuf> buffers) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || player.isSpectator() || !supports(player, menu) || !menu.stillValid(player)) return;
        var data = context.data();
        var header = ByteBuffer.wrap(data);
        var action = actions.get(channel.readIndex(header));
        if (action == null || header.remaining() < 9) return;
        int start = header.position();
        var pos = (BlockPos) ForeignMenuAccess.invoke(menu, "getBlockEntityPos");
        // The packet contains the block position followed by a boolean for
        // an optional dimension. Only a local, still-owned tile is actionable.
        if (pos == null || header.getLong() != pos.asLong() || header.get() != 0
                || !pos.closerToCenterThan(player.position(), 8)
                || player.level().getBlockEntity(pos) != ForeignMenuAccess.invoke(menu, "getBlockEntity")) return;
        var bytes = buffers.apply(data, player);
        try {
            bytes.readerIndex(start);
            var packet = action.create().newInstance();
            action.read().invoke(packet, bytes);
            if (bytes.isReadable()) return;
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                try {
                    // Core Lib verifies the publisher's sample indices and
                    // energy deltas before dispatching to the active menu.
                    channel.receive(packet, player);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot dispatch Trash Cans action", failure);
                }
            });
            context.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalArgumentException("Invalid Trash Cans action", failure);
        } finally {
            bytes.release();
        }
    }
}
