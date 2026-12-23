package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;

/** Resolve the publisher's recipe id on the server before its handler mutates the grid. */
final class OccultRecipes {
    private OccultRecipes() {}

    static boolean allowed(ServerPlayer player, Object id) {
        if (!(id instanceof Identifier key)) return false;
        var recipe = player.level().getServer().getRecipeManager()
            .byKey(ResourceKey.create(Registries.RECIPE, key)).orElse(null);
        return recipe != null && recipe.value() instanceof CraftingRecipe crafting
            && !DesktopItemSources.anyLockedSourceMatches(player, stack ->
                crafting.placementInfo().ingredients().stream().anyMatch(ingredient -> ingredient.test(stack)));
    }

    static ItemStack stack(ServerPlayer player, CompoundTag tag) {
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag)
            .result().orElse(ItemStack.EMPTY);
    }
}
