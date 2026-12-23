package com.salts_inventory_update.compat.fieldnet.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import dev.su5ed.mffs.menu.FortronMenu;
import dev.su5ed.mffs.util.inventory.ColoredSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.su5ed.mffs.screen.BaseScreen", remap = false)
abstract class FortronLabelsMixin {
    /** The host draws stacks and titles separately, so the publisher's slot
     * method never runs. Restore its live mode colours on the console plate. */
    @Inject(method = "extractLabels", at = @At("HEAD"), cancellable = true)
    private void siu$console(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        var owner = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (!(owner instanceof FortronMenu<?> menu)
                || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        for (var slot : menu.slots) {
            if (slot instanceof ColoredSlot tint && tint.shouldTint()) {
                graphics.fill(slot.x - 1, slot.y - 1, slot.x + 17, slot.y + 17, tint.getTintColor());
            }
        }
        ci.cancel();
    }
}
