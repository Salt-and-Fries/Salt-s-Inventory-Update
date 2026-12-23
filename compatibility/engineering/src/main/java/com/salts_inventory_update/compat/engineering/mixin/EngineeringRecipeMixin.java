package com.salts_inventory_update.compat.engineering.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** IE chooses the first available pattern and resolves the actual recipe slots. */
@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.common.gui.AssemblerMenu", remap = false)
abstract class EngineeringRecipeMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$owner;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$owner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$owner = owner; }

    @Override public String siu$craftTransferHandler() {
        return "blusunrize.immersiveengineering.common.util.compat.jei.AssemblerRecipeTransferHandler";
    }
}
