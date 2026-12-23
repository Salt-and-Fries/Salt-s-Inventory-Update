package com.salts_inventory_update.compat.reactors.mixin;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.reactors.ExtremeWindows;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "it.zerono.mods.zerocore.lib.client.gui.ModTileContainerScreen", remap = false)
abstract class PortCommandMixin {
    @Inject(method = "sendCommandToServer(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void siu$button(String name, CallbackInfo callback) {
        if (DesktopEnvironment.isModLoaded("bigreactors")
                && ExtremeWindows.route((AbstractContainerScreen<?>) (Object) this, name, null)) callback.cancel();
    }

    @Inject(method = "sendCommandToServer(Ljava/lang/String;Lnet/minecraft/nbt/CompoundTag;)V",
            at = @At("HEAD"), cancellable = true)
    private void siu$dump(String name, CompoundTag parameters, CallbackInfo callback) {
        if (DesktopEnvironment.isModLoaded("bigreactors")
                && ExtremeWindows.route((AbstractContainerScreen<?>) (Object) this, name, parameters)) callback.cancel();
    }
}
