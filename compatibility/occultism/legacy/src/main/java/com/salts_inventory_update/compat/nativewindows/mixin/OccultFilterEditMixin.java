package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.compat.nativewindows.ArsJar;
import com.salts_inventory_update.compat.nativewindows.LegacySpiritFilters;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.client.gui.spirit.SpiritTransporterGui", remap = false)
abstract class OccultFilterEditMixin implements DesktopNativeTextInput {
    @Shadow(remap = false) protected String tagFilter;
    @Shadow(remap = false) protected EditBox tagFilterTextField;

    @Override public boolean desktopNativeTextInputFocused() {
        return tagFilterTextField != null && tagFilterTextField.isFocused();
    }

    // Native mouseClicked calls EditBox.mouseClicked directly and returns before
    // the parent can move focus back from the blacklist button.
    @Inject(method = {"mouseClicked", "m_6375_"}, at = @At("HEAD"), remap = false)
    private void siu$focus(double x, double y, int button, CallbackInfoReturnable<Boolean> ci) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var menu = screen.getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                && tagFilterTextField.isMouseOver(x, y)) {
            screen.setFocused(tagFilterTextField);
            tagFilterTextField.setFocused(true);
        }
    }

    // The original keyPressed copies the field *before* processing backspace or
    // paste and only persists on native close. Forward the resulting value while
    // input still belongs to the exact desktop screen.
    @Inject(method = {"init", "m_7856_"}, at = @At("RETURN"), remap = false)
    private void siu$listen(CallbackInfo ci) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var menu = screen.getMenu();
        tagFilterTextField.setResponder(text -> {
            if (text.equals(tagFilter) || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu)
                return;
            tagFilter = text;
            var result = DesktopClientApi.routeNativePayload(screen, LegacySpiritFilters.textChannel(),
                    LegacySpiritFilters.textEdit(menu, text));
            // A contained spirit has no level entity to receive synced entity data.
            if (result == DesktopNativePayload.QUEUED) ArsJar.mirrorText(menu, text);
        });
    }
}
