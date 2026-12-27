package com.salts_inventory_update.compat.dire.mixin;

import com.salts_inventory_update.compat.nativewindows.DireWindows;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.direwolf20.justdirethings.client.screens.PotionCanisterScreen", remap = false)
abstract class DirePotionGaugeMixin {
    @Shadow(remap = false) private ItemStack potionCanister;

    @Inject(method = {"render", "extractBackground"}, at = @At("HEAD"))
    private void siu$refreshGauge(CallbackInfo callback) {
        potionCanister = DireWindows.liveCanister((AbstractContainerScreen<?>) (Object) this, potionCanister);
    }
}
