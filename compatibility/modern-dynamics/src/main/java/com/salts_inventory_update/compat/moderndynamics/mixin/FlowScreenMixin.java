package com.salts_inventory_update.compat.moderndynamics.mixin;

import com.salts_inventory_update.compat.nativewindows.FlowMenus;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.technici4n.moderndynamics.client.screen.AttachedIoScreen", remap = false)
abstract class FlowScreenMixin {
    @Shadow private Rect2i redstoneTabRect;

    @Inject(method = "updateRedstoneTabRect", at = @At("RETURN"))
    private void siu$syncTab(CallbackInfo ci) {
        if (((AbstractContainerScreen<?>) (Object) this).getMenu() instanceof FlowMenus.Tab tab)
            tab.siu$size(redstoneTabRect.getWidth(), redstoneTabRect.getHeight());
    }
}
