package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.refined.RefinedRecipeTarget;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.common.grid.AbstractCraftingGridContainerMenu",
        "com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridContainerMenu"}, remap = false)
abstract class RefinedRecipeMixin implements RefinedRecipeTarget {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$owner;

    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> context) { siu$owner = context; }
    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$owner; }
}
