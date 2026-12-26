package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The publisher's seal packet requires player.containerMenu to be the present.
 * Resolve the tile, player and gift solely from the authenticated desktop session. */
enum PresentActions implements DesktopServerWindowHandler<AbstractContainerMenu, ContainerListener> {
    PRESENT("present"), TRAPPED("trapped_present");

    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private final String id;
    PresentActions(String path) { id = "supplementaries:" + path; }

    static synchronized void bind() {
        for (var gift : values()) {
            var type = NativeMenuSupport.type(gift.id);
            if (type == null || !BOUND.add(type)) continue;
            DesktopServerApi.registerNativePayload(type, BuiltInRegistries.MENU.getKey(type), gift::seal);
            DesktopServerApi.registerWindow(type, gift);
        }
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    private boolean packed(BlockEntity tile) {
        return (boolean) ForeignMenuAccess.invoke(tile, this == TRAPPED ? "isPrimed" : "isPacked");
    }

    private void seal(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || player.isSpectator() || !menu.stillValid(player)
                || context.sessionId() != menu.containerId || !menu.getSlot(0).hasItem()) return;
        var tile = (BlockEntity) ForeignMenuAccess.invoke(menu, "getContainer");
        if (tile == null || tile.isRemoved() || player.level() != tile.getLevel()
                || player.level().getBlockEntity(tile.getBlockPos()) != tile || packed(tile)) return;
        var packet = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        String recipient;
        String note;
        try {
            recipient = this == PRESENT ? packet.readUtf(256) : "";
            note = this == PRESENT ? packet.readUtf(256) : "";
            if (packet.isReadable()) return;
        } catch (DecoderException | IndexOutOfBoundsException malformed) {
            context.reject("Invalid gift text");
            return;
        } finally {
            packet.release();
        }
        if (this == TRAPPED) {
            ForeignMenuAccess.invoke(tile, "updateState", new Class<?>[]{boolean.class}, true);
        } else {
            update(tile, player, true, recipient, note);
        }
        sync(tile);
    }

    // A recipient removing a sealed gift triggers unwrapping via a slot change.
    // This happens outside client input and can also originate in quick transfer.
    @Override public ContainerListener createState(DesktopServerSessionContext<AbstractContainerMenu, ContainerListener> c) {
        if (this == TRAPPED) return null;
        var tile = (BlockEntity) ForeignMenuAccess.invoke(c.menu(), "getContainer");
        if (tile == null || !packed(tile)) return null;
        var player = c.player();
        return new ContainerListener() {
            @Override public void slotChanged(AbstractContainerMenu menu, int slot, ItemStack stack) {
                if (slot == 0 && stack.isEmpty() && !tile.isRemoved() && packed(tile)) {
                    update(tile, player, false, "", "");
                    sync(tile);
                }
            }
            @Override public void dataChanged(AbstractContainerMenu menu, int property, int value) {}
        };
    }

    @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, ContainerListener> c) {
        if (c.state() != null) c.menu().addSlotListener(c.state());
    }

    @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, ContainerListener> c) {
        if (c.state() != null) c.menu().removeSlotListener(c.state());
    }

    private static void update(BlockEntity tile, ServerPlayer player, boolean seal, String recipient, String note) {
        ForeignMenuAccess.invoke(tile, "updateState",
                new Class<?>[]{boolean.class, String.class, String.class, String.class, Player.class},
                seal, recipient, player.getName().getString(), note, player);
    }

    private static void sync(BlockEntity tile) {
        tile.setChanged();
        var state = tile.getBlockState();
        tile.getLevel().sendBlockUpdated(tile.getBlockPos(), state, state, 3);
    }
}
