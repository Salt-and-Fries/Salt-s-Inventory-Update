package com.salts_inventory_update.compat.draconic.mixin;

import com.brandon3055.draconicevolution.api.crafting.IFusionRecipe;
import com.salts_inventory_update.compat.draconic.DraconicWindow;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Use JEI's original preview. Route its final intent only inside the owning SIU action. */
@Pseudo
@Mixin(targets = "com.brandon3055.draconicevolution.network.DraconicNetwork", remap = false)
abstract class DraconicNetworkMixin {
    @Inject(method = "sendFusionRecipeMove", at = @At("HEAD"), cancellable = true)
    private static void siu$transfer(RegistryAccess registries, RecipeHolder<IFusionRecipe> recipe, boolean maximum, CallbackInfo callback) {
        if (DraconicWindow.transfer(recipe.id(), maximum)) callback.cancel();
    }
}
