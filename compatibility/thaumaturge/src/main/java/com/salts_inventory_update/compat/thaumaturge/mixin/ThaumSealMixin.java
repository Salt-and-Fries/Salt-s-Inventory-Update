package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.leclowndu93150.thaumaturge.registry.TTMenus;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The inventory plate starts nine pixels above the bottom of the seal. */
@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.screen.golem.SealScreen", remap = false)
abstract class ThaumSealMixin {
    @Inject(method = {"renderBackgroundTexture", "extractBackgroundTexture"}, at = {
            @At(value = "INVOKE", ordinal = 1,
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"),
            @At(value = "INVOKE",
                    target = "Lcom/leclowndu93150/thaumaturge/client/screen/golem/SealScreen;blitBase(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIII)V")
    }, cancellable = true, require = 1)
    private void siu$separateTray(CallbackInfo ci) {
        var menu = ((AbstractContainerScreen<?>)(Object)this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, TTMenus.SEAL.get()) == menu) ci.cancel();
    }
}
