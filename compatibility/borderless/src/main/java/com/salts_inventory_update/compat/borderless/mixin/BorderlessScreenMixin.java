package com.salts_inventory_update.compat.borderless.mixin;

import com.salts_inventory_update.compat.borderless.DisplayOptions;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"de.nekeras.borderless.client.gui.ConfigScreen",
        "de.nekeras.borderless.neoforge.client.gui.ConfigScreen"}, remap = false)
abstract class BorderlessScreenMixin extends Screen {
    @Unique private DisplayOptions siu$initial;

    protected BorderlessScreenMixin(Component title) { super(title); }

    // The mod rebuilds Cancel's captured values in init, including on resize.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$open(CallbackInfo ci) {
        siu$initial = DisplayOptions.capture(getClass().getPackageName());
    }

    @Inject(method = "lambda$init$0", at = @At("HEAD"))
    private void siu$apply(CallbackInfo ci) {
        siu$initial = null;
    }

    // After resize the publisher's Cancel writes the draft back to the live
    // config. Forge can reload that write after removed() restores the options.
    // Take the same exit as Escape, with a single owner for rollback.
    @Inject(method = "lambda$init$1", at = @At("HEAD"), cancellable = true)
    private void siu$cancel(CallbackInfo ci) {
        onClose();
        ci.cancel();
    }

    @Override
    public void removed() {
        if (siu$initial != null) siu$initial.restore();
        super.removed();
    }
}
