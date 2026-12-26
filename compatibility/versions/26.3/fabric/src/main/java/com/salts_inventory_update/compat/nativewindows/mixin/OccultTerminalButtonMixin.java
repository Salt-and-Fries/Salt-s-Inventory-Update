package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopMouseButtons;
import com.salts_inventory_update.compat.nativewindows.OccultStorageWindow;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Occultism still uses 0 for a whole stack and 1 for half. Only translate
 * the terminal's comparison and payload, leaving SDL events intact for widgets. */
@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.client.gui.storage.StorageControllerGuiBase", remap = false)
abstract class OccultTerminalButtonMixin {
    @ModifyExpressionValue(method = "mouseClicked", require = 1, allow = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/input/MouseButtonEvent;button()I", remap = false))
    private int siu$terminalButton(int button) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (!(menu instanceof OccultStorageWindow.Target target) || target.siu$recipeOwner() == null) return button;
        return button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT
            ? DesktopMouseButtons.menuButton(button) : -1;
    }
}

