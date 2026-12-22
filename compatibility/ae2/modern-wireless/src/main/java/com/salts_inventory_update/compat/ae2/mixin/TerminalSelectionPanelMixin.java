package com.salts_inventory_update.compat.ae2.mixin;

import com.salts_inventory_update.compat.ae2.nativeview.AEWindow;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** WTLib 26 resolves this button to a global hotkey. ExtendedAE and WTLib
 * share one hotkey for two different cards. Keep the clicked definition
 * while we have it, and leave all non-desktop hotkeys alone. */
@Pseudo
@Mixin(targets = "de.mari_023.ae2wtlib.api.gui.TerminalSelectionPanel", remap = false)
public abstract class TerminalSelectionPanelMixin {
    @Inject(method = "lambda$new$0", at = @At("HEAD"), cancellable = true, remap = false)
    private static void salts$selectTerminal(@Coerce Object definition, Button button, CallbackInfo ci) {
        if (AEWindow.routeTerminalChoice(definition)) ci.cancel();
    }
}
