package com.salts_inventory_update.compat.modular.mixin;

import com.salts_inventory_update.compat.modular.RouterClient;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Capture the real widgets on transparent pixels above the old panel. */
@Pseudo
@Mixin(targets = {"me.desht.modularrouters.client.gui.widgets.button.BackButton",
        "me.desht.modularrouters.client.gui.MouseOverHelp$Button"}, remap = false)
abstract class EditorButtonMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$detachFromTitle(CallbackInfo ci) {
        if (!RouterClient.capturingEditor()) return;
        var button = (AbstractWidget) (Object) this;
        // Bulk starts two pixels below the top of its old header.
        button.setY(button.getY() - button.getHeight() - 3);
    }
}

