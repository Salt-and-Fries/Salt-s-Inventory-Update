package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.StyleManager;
import com.salts_inventory_update.compat.ae2.nativeview.CardWidgets;
import java.util.function.IntConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A local view built directly by the wireless parent, outside InitScreens. */
@Pseudo
@Mixin(targets = "com.ultramega.ae2importexportcard.screen.BlockPickerAmountScreen", remap = false)
public abstract class CardAmountPickerMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE", target =
            "Lappeng/client/gui/style/StyleManager;loadStyleDoc(Ljava/lang/String;)Lappeng/client/gui/style/ScreenStyle;"))
    private static ScreenStyle salts$cardStyle(String path, AEBaseScreen<?> parent, int amount, IntConsumer changed) {
        return parent.isDesktopHosted() ? StyleManager.loadIndependentStyleDoc("/screens/desktop/block_picker_amount.json")
                : StyleManager.loadStyleDoc(path);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void salts$pickerControls(CallbackInfo callback) {
        CardWidgets.picker((AEBaseScreen<?>) (Object) this);
    }
}
