package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Classic Pipes installs its own universal pattern writer per loader. */
@Pseudo
@Mixin(targets = "jagm.classicpipes.inventory.menu.RecipePipeMenu", remap = false)
abstract class ClassicPipeRecipeMixin implements NativeCraftingOwner {
    @Unique private static final String siu$patternHandler = "jagm.classicpipes.compat."
            + (DesktopEnvironment.isModLoaded("neoforge") ? "NeoForge"
                    : DesktopEnvironment.isModLoaded("forge") ? "Forge" : "Fabric") + "JEIPlugin$1";
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$recipe;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$recipe; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$recipe = owner; }
    @Override public String siu$craftTransferHandler() { return siu$patternHandler; }
}
