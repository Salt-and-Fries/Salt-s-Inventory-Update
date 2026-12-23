package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataByteBuf;
import com.brandon3055.draconicevolution.api.crafting.IFusionRecipe;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityForge;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.ByteBuf;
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
        return SaltsInventoryCompatibilityForge.ITEM_SLOTS;
    }

    static ResourceLocation channel(String path) {
        return ResourceIds.parse("salts_inventory_compat:draconic/" + path);
    }

    static MCDataByteBuf request(ByteBuf buffer, Player owner) {
        return new MCDataByteBuf(buffer);
    }

    static @Nullable IFusionRecipe recipe(Player player, ResourceLocation id) {
        var recipe = player.level().getRecipeManager().byKey(id).orElse(null);
        return recipe instanceof IFusionRecipe fusion ? fusion : null;
    }

    static int units(Ingredient ingredient) {
        return 1;
    }

    static boolean same(ItemStack a, ItemStack b) {
        return ItemStack.isSameItemSameTags(a, b);
    }

    static String readEnchant(MCDataByteBuf request) {
        return request.readString();
    }

    static boolean writeEnchant(DisenchanterMenu menu, MCDataByteBuf request, ResourceLocation selected) {
        var stack = menu.tile.itemHandler.getStackInSlot(0);
        var choices = stack.getEnchantmentTags();
        for (int i = 0; i < choices.size(); i++) {
            if (selected.toString().equals(choices.getCompound(i).getString("id"))) {
                request.writeString(selected.toString());
                return true;
            }
        }
        return false;
    }
}
