package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridContainerMenu;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridScreen;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Native onClose constructs a fresh Pattern Grid, replacing the menu's
 * listener. A hosted editor must instead return its live grid by identity. */
@Pseudo
@Mixin(targets = "com.ultramega.cabletiers.common.autocrafting.sidedinput.SidedInputScreen", remap = false)
abstract class RefinedSidedInputMixin implements DesktopNativeDialog {
    @Shadow(remap = false) @Final private PatternGridContainerMenu gridContainerMenu;
    @Unique private PatternGridScreen siu$grid;

    @Override public Screen desktopNativeParent(Screen inputOwner) {
        if (inputOwner instanceof PatternGridScreen grid && grid.getMenu() == gridContainerMenu)
            siu$grid = grid;
        return siu$grid;
    }

    @Redirect(method = "*", at = @At(value = "NEW", remap = false,
            target = "com/refinedmods/refinedstorage/common/autocrafting/patterngrid/PatternGridScreen"),
            remap = false, require = 1, allow = 1)
    private PatternGridScreen siu$restoreGrid(PatternGridContainerMenu menu, Inventory inventory, Component title) {
        return siu$grid != null && siu$grid.getMenu() == menu ? siu$grid : new PatternGridScreen(menu, inventory, title);
    }
}
