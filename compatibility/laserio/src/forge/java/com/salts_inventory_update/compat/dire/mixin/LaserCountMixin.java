package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.laserio.common.containers.CardItemContainer;
import com.direwolf20.laserio.common.containers.FilterCountContainer;
import com.direwolf20.laserio.common.containers.customhandler.FilterCountHandler;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Both legacy screens restore counts from the filter's private tag before
 * every render. Mirror the publisher's normal click through its count handler. */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.laserio.client.screens.FilterCountScreen",
        "com.direwolf20.laserio.client.screens.CardItemScreen"
}, remap = false)
abstract class LaserCountMixin {
    @ModifyArg(method = {"mouseScrolled(DDD)Z", "m_6050_(DDD)Z", "filterSlot(I)Z"}, index = 2,
            at = @At(value = "INVOKE", target = "Lcom/direwolf20/laserio/common/network/packets/PacketGhostSlot;<init>(ILnet/minecraft/world/item/ItemStack;I)V"))
    private int siu$previewCount(int slot, ItemStack sample, int count) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (count > 0 && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu) {
            if (menu instanceof FilterCountContainer standalone) {
                standalone.handler.setStackInSlotSave(slot, sample.copyWithCount(count));
            } else if (menu instanceof CardItemContainer card && card.filterHandler instanceof FilterCountHandler handler) {
                handler.setStackInSlotSave(slot - CardItemContainer.SLOTS, sample.copyWithCount(count));
            }
        }
        return count;
    }
}
