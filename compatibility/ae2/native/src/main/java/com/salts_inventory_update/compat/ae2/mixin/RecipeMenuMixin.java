package com.salts_inventory_update.compat.ae2.mixin;

import appeng.menu.AEBaseMenu;
import appeng.menu.me.items.CraftingTermMenu;
import appeng.menu.me.items.PatternEncodingTermMenu;
import com.salts_inventory_update.compat.ae2.nativeview.AEWindow;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import org.spongepowered.asm.mixin.Mixin;

/** AE2 15 and 26 include their handlers. AE2 19 delegates to the separate JEI integration. */
@Mixin(value = {CraftingTermMenu.class, PatternEncodingTermMenu.class}, remap = false)
public abstract class RecipeMenuMixin implements NativeRecipeMenu.Network {
    @Override public boolean siu$acceptsRecipeHandler(String name) {
        String handler = (Object) this instanceof PatternEncodingTermMenu
                ? "EncodePatternTransferHandler" : "UseCraftingRecipeTransfer";
        return name.equals("appeng.integration.modules.jei.transfer." + handler)
                || name.equals("tamaized.ae2jeiintegration.integration.modules.jei.transfer." + handler)
                || name.equals("appeng.client.integrations.jei.transfer." + handler);
    }

    @Override public boolean siu$hasRecipeTarget() {
        return AEWindow.hasRecipeTarget((AEBaseMenu) (Object) this);
    }

    @Override public void siu$invokeRecipeTransfer(Runnable action) {
        AEWindow.transferRecipe((AEBaseMenu) (Object) this, action);
    }
}
