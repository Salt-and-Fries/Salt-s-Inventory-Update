package com.salts_inventory_update.compat.refined;

import com.ultramega.refinedwirelessupgrades.common.network.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Only installed wireless grids may request an upgrade editor. The addon
 * verifies the actual upgrade stack, slot reference, position and permissions. */
final class RefinedWireless {
    private RefinedWireless() {}

    static void grid(MenuType<AbstractContainerMenu> type) {
        RefinedWindows.bind(type, OpenUpgradePayload.TYPE, OpenUpgradePayload.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx.getPlayer()));
        RefinedWindows.bind(type, UpdateBlockPickerAmountPayload.TYPE, UpdateBlockPickerAmountPayload.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx.getPlayer()));
    }

    static void upgrade(MenuType<AbstractContainerMenu> type, boolean selection) {
        RefinedWindows.bindOrdered(type, ReturnToGridPayload.TYPE, ReturnToGridPayload.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx.getPlayer()));
        if (!selection) return;
        RefinedWindows.bindOrdered(type, UpdateSelectedInventorySlotsPayload.TYPE, UpdateSelectedInventorySlotsPayload.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx.getPlayer()));
        RefinedWindows.bind(type, CurioSlotUpdatePayload.TYPE, CurioSlotUpdatePayload.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx.getPlayer()));
    }

    static void updates() {
        RefinedUpdates.register(SyncSelectedInventorySlotsPayload.TYPE, SyncSelectedInventorySlotsPayload.class,
                SyncSelectedInventorySlotsPayload.STREAM_CODEC, (packet, ctx) -> packet.handle(ctx.getPlayer()));
        RefinedUpdates.register(SyncSelectedCurioSlotsPayload.TYPE, SyncSelectedCurioSlotsPayload.class,
                SyncSelectedCurioSlotsPayload.STREAM_CODEC, (packet, ctx) -> packet.handle(ctx.getPlayer()));
    }
}
