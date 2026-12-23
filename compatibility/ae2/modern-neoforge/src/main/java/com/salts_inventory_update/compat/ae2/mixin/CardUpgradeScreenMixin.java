package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import com.salts_inventory_update.compat.ae2.nativeview.CardWidgets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.ultramega.ae2importexportcard.screen.UpgradeScreen", remap = false)
public abstract class CardUpgradeScreenMixin {
    /** The first 15 pixels are transparent above the accessory and armor rail. */
    public int desktopToolbarLeft() { return 15; }

    @Inject(method = "init", at = @At("RETURN"))
    private void salts$curiosButton(CallbackInfo callback) {
        CardWidgets.upgrades((AEBaseScreen<?>) (Object) this);
    }
}
