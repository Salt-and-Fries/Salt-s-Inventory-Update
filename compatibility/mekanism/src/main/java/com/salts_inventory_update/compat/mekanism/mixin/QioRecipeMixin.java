package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Both portable and placed dashboards can host three independent crafting windows. */
@Pseudo
@Mixin(targets = "mekanism.common.inventory.container.QIOItemViewerContainer", remap = false)
abstract class QioRecipeMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$owner;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$owner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$owner = owner; }

    @Override public boolean siu$hasCraftingGrid() {
        int selected = ((QIOItemViewerContainer) (Object) this).getSelectedCraftingGrid();
        return selected >= 0 && selected < 3;
    }

    @Override public String siu$craftTransferHandler() {
        return DesktopEnvironment.isModLoaded("neoforge")
                ? "mekanism.client.recipe_viewer.jei.JeiQIOCraftingTransferHandler"
                : "mekanism.client.jei.QIOCraftingTransferHandler";
    }
}
