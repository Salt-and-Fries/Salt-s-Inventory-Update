package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.core.network.packets.UpdateFilterFluidSlotsPacket;
import com.benbenlaw.core.network.packets.UpdateFilterSlotsPacket;
import com.benbenlaw.core.screen.util.slot.FilterFluidSlot;
import com.benbenlaw.core.screen.util.slot.FilterSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** BBL Core ghosts live in the upgrade dialog and the 1.21.11 importer's built-in row. */
final class CoreFilters {
    private CoreFilters() {}

    static boolean virtual(Slot slot) { return slot instanceof FilterSlot || slot instanceof FilterFluidSlot; }

    static void install(MenuType<AbstractContainerMenu> type) {
        BblMenus.route(type, UpdateFilterSlotsPacket.TYPE, UpdateFilterSlotsPacket.STREAM_CODEC,
                UpdateFilterSlotsPacket.HANDLER, (menu, request) -> BblMenus.matches(menu, request.slot(), FilterSlot.class));
        BblMenus.route(type, UpdateFilterFluidSlotsPacket.TYPE, UpdateFilterFluidSlotsPacket.STREAM_CODEC,
                UpdateFilterFluidSlotsPacket.HANDLER, (menu, request) -> BblMenus.matches(menu, request.slot(), FilterFluidSlot.class));
    }
}
