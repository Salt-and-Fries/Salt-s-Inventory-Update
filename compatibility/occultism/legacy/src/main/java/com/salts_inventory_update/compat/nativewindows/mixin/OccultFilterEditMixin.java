package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.compat.nativewindows.LegacySpiritFilters;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.client.gui.spirit.SpiritTransporterGui", remap = false)
abstract class OccultFilterEditMixin implements DesktopNativeTextInput {
    @Shadow(remap = false) protected String tagFilter;
    @Shadow(remap = false) protected EditBox tagFilterTextField;

    @Override public boolean desktopNativeTextInputFocused() {
        return tagFilterTextField != null && tagFilterTextField.isFocused();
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
            DesktopClientApi.routeNativePayload(screen, LegacySpiritFilters.textChannel(), LegacySpiritFilters.textEdit(menu, text));
        });
    }
}
