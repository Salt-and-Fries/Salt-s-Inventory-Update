package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;

public final class SaltsInventoryCompatibilityFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CompatibilityBootstrap.initializeCommon();
        if (DesktopEnvironment.isModLoaded("croptopia") && DesktopEnvironment.isModLoaded("patchouli")) {
            // Patchouli 26.1-94 consumes Fabric's synchronized recipes but doesn't
            // request the serializers used by Croptopia's guide. Register on both
            // sides so the server sends the actual recipes, including pack edits.
            RecipeSynchronization.synchronizeRecipeSerializer(ShapedRecipe.SERIALIZER);
            RecipeSynchronization.synchronizeRecipeSerializer(ShapelessRecipe.SERIALIZER);
            RecipeSynchronization.synchronizeRecipeSerializer(SmeltingRecipe.SERIALIZER);
            RecipeSynchronization.synchronizeRecipeSerializer(SmokingRecipe.SERIALIZER);
            RecipeSynchronization.synchronizeRecipeSerializer(CampfireCookingRecipe.SERIALIZER);
        }
    }
}
