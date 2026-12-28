package com.salts_inventory_update.compat.undergarden.mixin;

import java.util.Arrays;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "quek.undergarden.compat.jei.category.InfusingJEIRecipeCategory", remap = false)
abstract class InfusingCategoryMixin {
    // 0.9.7 draws both conversions and item infusions through InfusingRecipe, but
    // registers the conversion class. JEI then rejects the entire mixed recipe list.
    @ModifyArg(method = "<clinit>", index = 2, at = @At(value = "INVOKE",
            target = "Lmezz/jei/api/recipe/RecipeType;create(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Class;)Lmezz/jei/api/recipe/RecipeType;"))
    private static Class<?> siu$infusingType(Class<?> type) {
        if (!type.getName().equals("quek.undergarden.recipe.InfuserConversionRecipe")) return type;
        return Arrays.stream(type.getInterfaces())
                .filter(parent -> parent.getName().equals("quek.undergarden.recipe.InfusingRecipe"))
                .findFirst().orElseThrow();
    }
}
