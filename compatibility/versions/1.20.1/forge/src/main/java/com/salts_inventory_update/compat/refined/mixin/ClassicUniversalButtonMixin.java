package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.ultramega.universalgrid.item.WirelessUniversalGrid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.ultramega.universalgrid.gui.UniversalGridSwitchGridTypeSideButton", remap = false)
abstract class ClassicUniversalButtonMixin {
    // The settings packet already identifies the owning session. An additional
    // inventory-wide shortcut can open the wrong grid or toggle the new one off.
    @Inject(method = {"onPress", "m_5691_"}, at = @At(value = "INVOKE",
            target = "Lcom/refinedmods/refinedstorage/screen/KeyInputListener;findAndOpen([Lnet/minecraft/world/item/Item;)V",
            remap = false), cancellable = true, remap = false)
    private void siu$singleRequest(CallbackInfo ci) {
        if (DesktopClientApi.currentNativeMenu() instanceof GridContainerMenu menu
                && menu.getGrid() instanceof WirelessUniversalGrid && menu.getDisabledSlotNumber() >= 0) ci.cancel();
    }
}
