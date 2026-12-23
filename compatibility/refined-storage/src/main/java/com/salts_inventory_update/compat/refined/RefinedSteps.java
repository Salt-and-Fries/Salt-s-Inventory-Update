package com.salts_inventory_update.compat.refined;

import com.ultramega.stepcrafter.common.packet.c2s.*;
import com.ultramega.stepcrafter.common.packet.s2c.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Step Crafter uses Refined Storage's transport and finds its target through player.containerMenu. */
final class RefinedSteps {
    private RefinedSteps() {}

    static void bind(MenuType<AbstractContainerMenu> type, String name) {
        if (name.equals("step_crafting_monitor")) {
            RefinedWindows.bindOrdered(type, StepCraftingMonitorCancelPacket.PACKET_TYPE,
                    StepCraftingMonitorCancelPacket.STREAM_CODEC, StepCraftingMonitorCancelPacket::handle);
            RefinedWindows.bindOrdered(type, StepCraftingMonitorCancelAllPacket.PACKET_TYPE,
                    StepCraftingMonitorCancelAllPacket.STREAM_CODEC, (packet, ctx) -> StepCraftingMonitorCancelAllPacket.handle(ctx));
            return;
        }
        if (!name.endsWith("_manager")) {
            RefinedWindows.bind(type, StepNameChangePacket.PACKET_TYPE,
                    StepNameChangePacket.STREAM_CODEC, StepNameChangePacket::handle);
        }
        // A single drag can touch many distinct pattern slots. Never collapse those edits by channel.
        RefinedWindows.bindOrdered(type, PatternResourceDefaultAmountsPacket.PACKET_TYPE,
                PatternResourceDefaultAmountsPacket.STREAM_CODEC, PatternResourceDefaultAmountsPacket::handle);
        RefinedWindows.bindOrdered(type, PatternResourceSlotChangePacket.PACKET_TYPE,
                PatternResourceSlotChangePacket.STREAM_CODEC, PatternResourceSlotChangePacket::handle);
        RefinedWindows.bindOrdered(type, PatternResourceFilterSlotChangePacket.PACKET_TYPE,
                PatternResourceFilterSlotChangePacket.STREAM_CODEC, PatternResourceFilterSlotChangePacket::handle);
        RefinedWindows.bindOrdered(type, PatternResourceSlotAmountChangePacket.PACKET_TYPE,
                PatternResourceSlotAmountChangePacket.STREAM_CODEC, PatternResourceSlotAmountChangePacket::handle);
    }

    static void grid(MenuType<AbstractContainerMenu> type) {
        RefinedWindows.bind(type, RequestMaintainableResourcesPacket.PACKET_TYPE,
                RequestMaintainableResourcesPacket.STREAM_CODEC, RequestMaintainableResourcesPacket::handle);
        RefinedWindows.bindOrdered(type, StepCraftingRequestPacket.PACKET_TYPE,
                StepCraftingRequestPacket.STREAM_CODEC, StepCraftingRequestPacket::handle);
    }

    static void updates() {
        RefinedUpdates.register(PatternResourceSlotUpdatePacket.PACKET_TYPE, PatternResourceSlotUpdatePacket.class,
                PatternResourceSlotUpdatePacket.STREAM_CODEC, PatternResourceSlotUpdatePacket::handle);
        RefinedUpdates.register(SetMaintainableResourcesPacket.PACKET_TYPE, SetMaintainableResourcesPacket.class,
                SetMaintainableResourcesPacket.STREAM_CODEC, SetMaintainableResourcesPacket::handle);
        RefinedUpdates.register(StepCraftingMonitorActivePacket.PACKET_TYPE, StepCraftingMonitorActivePacket.class,
                StepCraftingMonitorActivePacket.STREAM_CODEC, StepCraftingMonitorActivePacket::handle);
        RefinedUpdates.register(StepCraftingMonitorTaskAddedPacket.PACKET_TYPE, StepCraftingMonitorTaskAddedPacket.class,
                StepCraftingMonitorTaskAddedPacket.STREAM_CODEC, StepCraftingMonitorTaskAddedPacket::handle);
        RefinedUpdates.register(StepCraftingMonitorTaskRemovedPacket.PACKET_TYPE, StepCraftingMonitorTaskRemovedPacket.class,
                StepCraftingMonitorTaskRemovedPacket.STREAM_CODEC, StepCraftingMonitorTaskRemovedPacket::handle);
        RefinedUpdates.register(StepCraftingMonitorTaskStatusChangedPacket.PACKET_TYPE, StepCraftingMonitorTaskStatusChangedPacket.class,
                StepCraftingMonitorTaskStatusChangedPacket.STREAM_CODEC, StepCraftingMonitorTaskStatusChangedPacket::handle);
        RefinedUpdates.register(StepManagerActivePacket.PACKET_TYPE, StepManagerActivePacket.class,
                StepManagerActivePacket.STREAM_CODEC, StepManagerActivePacket::handle);
        RefinedUpdates.register(StepNameUpdatePacket.PACKET_TYPE, StepNameUpdatePacket.class,
                StepNameUpdatePacket.STREAM_CODEC, StepNameUpdatePacket::handle);
    }
}
