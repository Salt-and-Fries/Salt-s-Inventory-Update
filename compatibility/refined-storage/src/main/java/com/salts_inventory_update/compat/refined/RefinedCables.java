package com.salts_inventory_update.compat.refined;

import com.ultramega.cabletiers.common.advancedfilter.AdvancedResourceSlot;
import com.ultramega.cabletiers.common.packet.c2s.*;
import com.ultramega.cabletiers.common.packet.s2c.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Cable Tiers reuses RS's packet context. Only the advanced filter menus
 * own its tag selectors, and the processor sides belong to the base Pattern Grid. */
final class RefinedCables {
    private RefinedCables() {}

    static void bind(MenuType<AbstractContainerMenu> type, String name) {
        if (name.endsWith("_autocrafter")) {
            RefinedWindows.bind(type, TieredAutocrafterNameChangePacket.PACKET_TYPE,
                    TieredAutocrafterNameChangePacket.STREAM_CODEC, TieredAutocrafterNameChangePacket::handle);
            return;
        }
        RefinedWindows.resources(type);
        if (name.endsWith("_interface") && !name.endsWith("_disk_interface")) return;
        RefinedWindows.bindOrdered(type, ChangeAdvancedResourceSlotPacket.PACKET_TYPE,
                ChangeAdvancedResourceSlotPacket.STREAM_CODEC, (packet, ctx) -> {
                    if (filter(ctx.getPlayer().containerMenu, packet.index()))
                        ChangeAdvancedResourceSlotPacket.handle(packet, ctx);
                });
        RefinedWindows.bindOrdered(type, SetAdvancedFilterPacket.PACKET_TYPE,
                SetAdvancedFilterPacket.STREAM_CODEC, (packet, ctx) -> {
                    if (filter(ctx.getPlayer().containerMenu, packet.slotIndex()))
                        SetAdvancedFilterPacket.handle(packet, ctx);
                });
    }

    private static boolean filter(AbstractContainerMenu menu, int index) {
        return index >= 0 && index < menu.slots.size() && menu.getSlot(index) instanceof AdvancedResourceSlot;
    }

    static void pattern(MenuType<AbstractContainerMenu> type) {
        RefinedWindows.bind(type, RequestSidedResourcesPacket.PACKET_TYPE,
                RequestSidedResourcesPacket.STREAM_CODEC, RequestSidedResourcesPacket::handle);
        RefinedWindows.bindOrdered(type, SetSidedResourcesOnPatternGridBlockPacket.PACKET_TYPE,
                SetSidedResourcesOnPatternGridBlockPacket.STREAM_CODEC, SetSidedResourcesOnPatternGridBlockPacket::handle);
    }

    static void updates() {
        RefinedUpdates.register(ClearSidedResourceOnPatternGridMenuPacket.PACKET_TYPE, ClearSidedResourceOnPatternGridMenuPacket.class,
                ClearSidedResourceOnPatternGridMenuPacket.STREAM_CODEC, ClearSidedResourceOnPatternGridMenuPacket::handle);
        RefinedUpdates.register(ReplaceSidedResourceOnPatternGridMenuPacket.PACKET_TYPE, ReplaceSidedResourceOnPatternGridMenuPacket.class,
                ReplaceSidedResourceOnPatternGridMenuPacket.STREAM_CODEC, ReplaceSidedResourceOnPatternGridMenuPacket::handle);
        RefinedUpdates.register(SetSidedResourcesOnPatternGridMenuPacket.PACKET_TYPE, SetSidedResourcesOnPatternGridMenuPacket.class,
                SetSidedResourcesOnPatternGridMenuPacket.STREAM_CODEC, SetSidedResourcesOnPatternGridMenuPacket::handle);
        RefinedUpdates.register(ShouldOpenAdvancedFilterPacket.PACKET_TYPE, ShouldOpenAdvancedFilterPacket.class,
                ShouldOpenAdvancedFilterPacket.STREAM_CODEC, ShouldOpenAdvancedFilterPacket::handle);
        RefinedUpdates.register(TieredAutocrafterLockedUpdatePacket.PACKET_TYPE, TieredAutocrafterLockedUpdatePacket.class,
                TieredAutocrafterLockedUpdatePacket.STREAM_CODEC, TieredAutocrafterLockedUpdatePacket::handle);
        RefinedUpdates.register(TieredAutocrafterNameUpdatePacket.PACKET_TYPE, TieredAutocrafterNameUpdatePacket.class,
                TieredAutocrafterNameUpdatePacket.STREAM_CODEC, TieredAutocrafterNameUpdatePacket::handle);
        RefinedUpdates.register(UpdateAdvancedFilterPacket.PACKET_TYPE, UpdateAdvancedFilterPacket.class,
                UpdateAdvancedFilterPacket.STREAM_CODEC, UpdateAdvancedFilterPacket::handle);
    }
}
