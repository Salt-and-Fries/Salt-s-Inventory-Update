package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.screen.FluidAmountScreen;
import com.refinedmods.refinedstorage.screen.grid.AlternativesScreen;
import com.refinedmods.refinedstorage.screen.grid.CraftingPreviewScreen;
import com.refinedmods.refinedstorage.screen.grid.CraftingSettingsScreen;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.screen.grid.CraftingPreviewScreen",
        "com.refinedmods.refinedstorage.screen.grid.AlternativesScreen"}, remap = false)
abstract class ClassicPreviewMixin implements DesktopNativeDialog {
    @Shadow(remap = false) @Final private Screen parent;
    @Override public Screen desktopNativeParent(Screen inputOwner) {
        // RS replaces the amount page but stores the grid as its return target.
        // Admit that transition only from the page of the very same grid.
        if ((Object) this instanceof CraftingPreviewScreen && inputOwner instanceof CraftingSettingsScreen amount
                && amount.getParent() == parent) return amount;
        // Fluid alternatives likewise store the grid even when opened
        // from the amount page. Item alternatives already retain the page.
        if ((Object) this instanceof AlternativesScreen && inputOwner instanceof FluidAmountScreen amount
                && amount.getParent() == parent) return amount;
        return parent;
    }
}
