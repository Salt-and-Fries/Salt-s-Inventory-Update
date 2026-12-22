package com.salts_inventory_update.compat.ae2.mixin;

import appeng.menu.AEBaseMenu;
import appeng.menu.me.items.CraftingTermMenu;
import appeng.menu.me.items.PatternEncodingTermMenu;
import com.salts_inventory_update.compat.ae2.nativeview.AEWindow;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import org.spongepowered.asm.mixin.Mixin;

/** AE2 JEI Integration registers handlers for these two terminal families. */
@Mixin(value = {CraftingTermMenu.class, PatternEncodingTermMenu.class}, remap = false)
public abstract class RecipeMenuMixin implements NativeRecipeMenu {
    @Override public boolean siu$hasRecipeTarget() {
        return AEWindow.hasRecipeTarget((AEBaseMenu) (Object) this);
    }

    @Override public void siu$invokeRecipeTransfer(Runnable action) {
        AEWindow.transferRecipe((AEBaseMenu) (Object) this, action);
    }
}
