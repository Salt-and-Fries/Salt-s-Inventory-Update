package com.salts_inventory_update.compat.engineering.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.compat.engineering.EngineeringMenus;
import com.salts_inventory_update.compat.engineering.EngineeringWire;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"blusunrize.immersiveengineering.client.gui.IEContainerScreen",
        "blusunrize.immersiveengineering.client.gui.MaintenanceKitScreen"}, remap = false)
abstract class EngineeringControlsMixin {
    @Inject(method = {"sendUpdateToServer", "sendMessage"}, at = @At("HEAD"), cancellable = true)
    private void siu$update(CompoundTag tag, CallbackInfo ci) {
        var owner = (AbstractContainerScreen<?>) (Object) this;
        if (DesktopClientApi.routeNativePayload(owner, EngineeringMenus.UPDATE,
                EngineeringWire.action(owner.getMenu().containerId, tag)) != DesktopNativePayload.UNHOSTED) ci.cancel();
    }
}
