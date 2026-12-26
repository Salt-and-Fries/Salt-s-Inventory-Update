package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import java.util.Optional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Amendments 26.1.2-3.1.1 compares only pages, dropping the title when signing a reopened book. */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.amendments.client.gui.LecternBookEditScreen", remap = false)
abstract class AmendmentsBookSigningMixin {
    @ModifyExpressionValue(method = "saveChanges(Ljava/util/Optional;Z)V", remap = false, require = 1,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/mehvahdjukaar/amendments/client/gui/LecternBookEditScreen;isModified()Z"))
    private boolean siu$includeTitleChange(boolean changed, Optional<String> title, boolean takeBook) {
        return changed || (!takeBook && title.isPresent() && !title.get().isBlank() && DesktopClientApi.isDesktopAvailable());
    }
}
