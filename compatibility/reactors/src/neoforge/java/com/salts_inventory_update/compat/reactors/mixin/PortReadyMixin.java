package com.salts_inventory_update.compat.reactors.mixin;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.reactors.ExtremeWindows;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "it.zerono.mods.zerocore.lib.item.inventory.container.ModContainer", remap = false)
abstract class PortReadyMixin {
    @Inject(method = "onScreenOpened", at = @At("HEAD"), cancellable = true)
    private void siu$deferToVisiblePort(CallbackInfo callback) {
        var menu = (AbstractContainerMenu) (Object) this;
        if (DesktopEnvironment.isModLoaded("bigreactors") && ExtremeWindows.find(menu.containerId) == menu)
            callback.cancel();
    }
}
