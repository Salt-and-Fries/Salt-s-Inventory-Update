package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.api.support.slotreference.SlotReference;
import com.refinedmods.refinedstorage.common.support.packet.c2s.UseSlotReferencedItemPacket;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.input.KeyEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

final class RefinedVersion {
    private RefinedVersion() {}

    static ResourceLocation button(boolean hovered) {
        return ResourceLocation.fromNamespaceAndPath("minecraft", hovered ? "widget/button_highlighted" : "widget/button");
    }

    static ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "refinedstorage/windows");
    }

    // Grid pin subscriptions arrived in Refined Storage 3.
    static void bindGrid(MenuType<AbstractContainerMenu> type) {}
    static void registerUpdates() {}

    static SlotReference activatedSlot(UseSlotReferencedItemPacket packet) {
        return packet.slotReference();
    }

    static ItemStack resolve(SlotReference slot, Player player) {
        return slot.resolve(player).orElse(ItemStack.EMPTY);
    }

    static final class View extends RefinedClient.Template {
        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, KeyEvent event) {
            if (event.isEscape()) return leaveFlowDetails(context);
            return gridShortcut(context, key -> key.matches(event.key(), event.scancode()),
                    screen -> screen.keyPressed(event.key(), event.scancode(), event.modifiers()));
        }

        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                            ResourceLocation channel, byte[] data) {
            applyUpdate(context, channel.toString(), data);
        }
    }
}
