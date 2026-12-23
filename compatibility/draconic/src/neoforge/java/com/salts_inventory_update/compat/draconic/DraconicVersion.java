package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataByteBuf;
import com.brandon3055.draconicevolution.api.crafting.IFusionRecipe;
import com.brandon3055.draconicevolution.api.crafting.StackIngredient;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityNeoForge;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import com.salts_inventory_update.compat.nativewindows.WrappedInventorySlots;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jspecify.annotations.Nullable;

/** Keep recipe, component and packet differences local to each release. */
final class DraconicVersion {
    private DraconicVersion() {}

    static WrappedInventorySlots slots() {
        return SaltsInventoryCompatibilityNeoForge.ITEM_SLOTS;
    }

    static ResourceLocation channel(String path) {
        return ResourceLocation.parse("salts_inventory_compat:draconic/" + path);
    }

    static MCDataByteBuf request(ByteBuf buffer, Player owner) {
        return new MCDataByteBuf(buffer, owner.registryAccess());
    }

    static @Nullable IFusionRecipe recipe(Player player, ResourceLocation id) {
        var recipe = player.level().getRecipeManager().byKey(id).map(holder -> holder.value()).orElse(null);
        return recipe instanceof IFusionRecipe fusion ? fusion : null;
    }

    static int units(Ingredient ingredient) {
        return ingredient.getCustomIngredient() instanceof StackIngredient stack ? stack.getCount() : 1;
    }

    static boolean same(ItemStack a, ItemStack b) {
        return ItemStack.isSameItemSameComponents(a, b);
    }

    static String readEnchant(MCDataByteBuf request) {
        return request.readResourceLocation().toString();
    }

    static boolean writeEnchant(DisenchanterMenu menu, MCDataByteBuf request, ResourceLocation selected) {
        var stack = menu.tile.itemHandler.getStackInSlot(0);
        var choices = stack.get(DataComponents.ENCHANTMENTS);
        if (choices == null || choices.keySet().stream().noneMatch(entry ->
                entry.unwrapKey().map(key -> key.location().equals(selected)).orElse(false))) return false;
        request.writeResourceLocation(selected);
        return true;
    }
}
