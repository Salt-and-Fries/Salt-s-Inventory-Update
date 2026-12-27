package com.salts_inventory_update.compat.moderndynamics.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.compat.nativewindows.FlowMenus;
import dev.technici4n.moderndynamics.gui.menu.FluidConfigSlot;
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
abstract class FlowScreenMixin implements DesktopNativeSlotDecorations {
    @Shadow private Rect2i redstoneTabRect;

    // Fluid samples are not ItemStacks. Only the attachment screen knows how to paint them.
    @Override public boolean desktopDecorateEmptySlot(int menuSlotId) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return menu.getSlot(menuSlotId) instanceof FluidConfigSlot;
    }

    @Inject(method = "updateRedstoneTabRect", at = @At("RETURN"))
    private void siu$syncTab(CallbackInfo ci) {
        if (((AbstractContainerScreen<?>) (Object) this).getMenu() instanceof FlowMenus.Tab tab)
            tab.siu$size(redstoneTabRect.getWidth(), redstoneTabRect.getHeight());
    }
}
