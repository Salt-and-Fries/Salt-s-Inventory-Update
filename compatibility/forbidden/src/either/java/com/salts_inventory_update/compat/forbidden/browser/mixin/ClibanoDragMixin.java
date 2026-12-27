package com.salts_inventory_update.compat.forbidden.browser.mixin;

import com.salts_inventory_update.compat.nativewindows.ForbiddenClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** 26.1.2 and 26.2 reset their drag state only at the next mouse press. */
@Pseudo
@Mixin(targets = "com.stal111.forbidden_arcanus.client.gui.screen.MaterialListComponent", remap = false)
abstract class ClibanoDragMixin implements ForbiddenClient.MaterialDrag {
    @Shadow(remap = false) private boolean scrolling;

    @Override public void siu$releaseMaterialDrag() {
        scrolling = false;
    }
}
