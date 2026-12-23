package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ChiselWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** On 1.20.1 the held chisel reads its contents directly from NBT. A player
 * snapshot can replace that NBT without calling the menu slot's change listener. */
@Pseudo
@Mixin(targets = "com.supermartijn642.rechiseled.screen.BaseChiselingContainer", remap = false)
public abstract class ChiselRecipeMixin implements ChiselWindow.RecipeSource {
    @Shadow protected abstract void findRecipe();

    @Override public void siu$refreshRecipe() {
        findRecipe();
    }
}
