package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.refined.RefinedClient;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Ctrl-transfer asks JEI's full-screen recipe GUI for a parent. In a desktop
 * browser that lookup returns null. Supply the exact grid only during that call. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.RefinedStorageClientApiImpl", remap = false)
abstract class RefinedRecipeParentMixin {
    @ModifyVariable(method = "openAutocraftingPreview", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
    private Screen siu$previewParent(Screen parent) {
        return parent != null ? parent : RefinedClient.recipeParent();
    }
}
