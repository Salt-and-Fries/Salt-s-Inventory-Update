package com.salts_inventory_update.compat.modular.mixin;

import com.salts_inventory_update.compat.modular.RouterRelease;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** FILTER_STRINGS rejects a seventh entry in both its disk and packet codecs.
 * The publisher builds the six delete buttons but never retains Add. */
@Pseudo
@Mixin(targets = {"me.desht.modularrouters.client.gui.filter.TagFilterScreen",
        "me.desht.modularrouters.client.gui.filter.ModFilterScreen",
        "me.desht.modularrouters.client.gui.filter.RegexFilterScreen"}, remap = false)
abstract class FilterCapacityMixin {
    @Shadow(remap = false) @Final private List<AbstractWidget> deleteButtons;
    @Unique private AbstractWidget siu$add;

    @Inject(method = "init", at = @At("RETURN"))
    private void siu$bindAdd(CallbackInfo ci) {
        if (!RouterRelease.COMPONENT_FILTERS) return;
        // An open tag chooser hides all delete buttons. Keep the last confirmed
        // capacity across resize until the publisher receives another reply.
        boolean available = siu$add == null ? siu$space() : siu$add.active;
        for (var child : ((Screen) (Object) this).children()) {
            if (child instanceof AbstractWidget button && button.getClass().getName()
                    .equals("me.desht.modularrouters.client.gui.filter.Buttons$AddButton")) {
                siu$add = button;
                button.active = available;
                break;
            }
        }
    }

    @Inject(method = "resync", at = @At("RETURN"))
    private void siu$capacity(CallbackInfo ci) {
        // Replies close the chooser and refresh the real rows before this hook.
        if (siu$add != null) siu$add.active = siu$space();
    }

    @Unique private boolean siu$space() {
        return !deleteButtons.get(deleteButtons.size() - 1).visible;
    }
}
