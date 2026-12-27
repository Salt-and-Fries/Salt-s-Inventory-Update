package com.salts_inventory_update.compat.neovitae.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** The publisher's handler sets the mode and sends a template without spending any ingredients. */
@Pseudo
@Mixin(targets = "com.breakinblocks.neovitae.common.menu.SanguineCrafterMenu", remap = false)
abstract class VitaeCrafterMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$crafterOwner;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$crafterOwner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$crafterOwner = owner; }

    @Override public String siu$craftTransferHandler() {
        return "com.breakinblocks.neovitae.compat.jei.SanguineCrafterTransferHandler";
    }
}
