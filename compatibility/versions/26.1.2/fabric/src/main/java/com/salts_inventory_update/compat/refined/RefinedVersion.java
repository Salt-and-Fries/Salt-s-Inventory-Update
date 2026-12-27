package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.support.packet.c2s.UseSlotReferencedItemPacket;
import com.refinedmods.refinedstorage.common.support.packet.c2s.GridAutocraftingTasksSubscriptionPacket;
import com.refinedmods.refinedstorage.common.support.packet.s2c.GridAutocraftingTaskAddedPacket;
import com.refinedmods.refinedstorage.common.support.packet.s2c.GridAutocraftingTaskRemovedPacket;
import com.refinedmods.refinedstorage.common.support.packet.s2c.GridAutocraftingTasksUpdatePacket;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

final class RefinedVersion {
    private RefinedVersion() {}

    static Identifier button(boolean hovered) {
        return Identifier.fromNamespaceAndPath("minecraft", hovered ? "widget/button_highlighted" : "widget/button");
    }

    static Identifier id() {
        return Identifier.fromNamespaceAndPath("salts_inventory_compat", "refinedstorage/windows");
    }

    static void bindGrid(MenuType<AbstractContainerMenu> type) {
        RefinedWindows.bind(type, GridAutocraftingTasksSubscriptionPacket.PACKET_TYPE,
                GridAutocraftingTasksSubscriptionPacket.STREAM_CODEC, GridAutocraftingTasksSubscriptionPacket::handle);
    }

    static void registerUpdates() {
        RefinedUpdates.register(GridAutocraftingTaskAddedPacket.PACKET_TYPE, GridAutocraftingTaskAddedPacket.class,
                GridAutocraftingTaskAddedPacket.STREAM_CODEC, GridAutocraftingTaskAddedPacket::handle);
        RefinedUpdates.register(GridAutocraftingTaskRemovedPacket.PACKET_TYPE, GridAutocraftingTaskRemovedPacket.class,
                GridAutocraftingTaskRemovedPacket.STREAM_CODEC, GridAutocraftingTaskRemovedPacket::handle);
        RefinedUpdates.register(GridAutocraftingTasksUpdatePacket.PACKET_TYPE, GridAutocraftingTasksUpdatePacket.class,
                GridAutocraftingTasksUpdatePacket.STREAM_CODEC, GridAutocraftingTasksUpdatePacket::handle);
    }

    static PlayerSlotReference activatedSlot(UseSlotReferencedItemPacket packet) {
        return packet.playerSlotReference();
    }

    static ItemStack resolve(PlayerSlotReference slot, Player player) {
        return slot.get(player);
    }

    static final class View extends RefinedClient.Template {
        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, KeyEvent event) {
            return event.isEscape() && leaveFlowDetails(context);
        }

        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                            Identifier channel, byte[] data) {
            applyUpdate(context, channel.toString(), data);
        }
    }
}
