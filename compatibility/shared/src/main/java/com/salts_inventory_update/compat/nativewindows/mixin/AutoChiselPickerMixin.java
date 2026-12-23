package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The original compact mode layers the palette over the machine slots.
 * Hosted windows already reserve an exterior region for the whole picker. */
@Pseudo
@Mixin(targets = "io.github.chiselteam.chisel.client.gui.AutoChiselScreen", remap = false)
abstract class AutoChiselPickerMixin {
    @Shadow private boolean widthTooNarrow;
    @Shadow private boolean pickerOpen;
    @Shadow private EditBox searchBox;
    @Shadow private int page;
    @Shadow protected abstract void positionPickerWidgets();
    @Shadow protected abstract void updatePageButtons();
    @Unique private EditBox siu$previousSearch;

    @Unique private boolean siu$hosted() {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }

    @Inject(method = "updateScreenPosition", at = @At("HEAD"))
    private void siu$separatePicker(CallbackInfoReturnable<Integer> ci) {
        if (widthTooNarrow && pickerOpen && siu$hosted()) widthTooNarrow = false;
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void siu$rememberSearch(CallbackInfo ci) {
        if (pickerOpen && siu$hosted()) siu$previousSearch = searchBox;
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void siu$restorePicker(CallbackInfo ci) {
        var previous = siu$previousSearch;
        if (previous == null) return;
        siu$previousSearch = null;
        // init creates hidden replacement controls even when pickerOpen is still true.
        positionPickerWidgets();
        searchBox.setVisible(true);
        int selectedPage = page;
        searchBox.setValue(previous.getValue());
        page = selectedPage;
        updatePageButtons();
        if (previous.isFocused()) ((AbstractContainerScreen<?>) (Object) this).setFocused(searchBox);
    }
}
