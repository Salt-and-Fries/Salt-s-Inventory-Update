package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.laserio.common.containers.customslot.FilterBasicSlot;
import com.direwolf20.laserio.common.network.data.GhostSlotPayload;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge stores each ghost quantity separately from its one-item sample.
 * Re-reading the slot before the reply would otherwise lose earlier notches. */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.laserio.client.screens.FilterCountScreen",
        "com.direwolf20.laserio.client.screens.CardItemScreen"
}, remap = false)
abstract class LaserCountMixin {
    @ModifyExpressionValue(method = {"mouseScrolled(DDDD)Z", "filterSlot(I)Z"}, at = @At(value = "NEW",
            target = "com/direwolf20/laserio/common/network/data/GhostSlotPayload"))
    private GhostSlotPayload siu$previewCount(GhostSlotPayload edit) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (edit.count() > 0 && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                && menu.getSlot(edit.slotNumber()) instanceof FilterBasicSlot sample && sample.isCount) {
            sample.set(edit.stack().copyWithCount(edit.count()));
        }
        return edit;
    }
}
