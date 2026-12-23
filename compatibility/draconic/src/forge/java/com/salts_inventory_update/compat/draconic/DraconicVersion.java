package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataByteBuf;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityForge;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.ByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

/** Publisher versions differ in how they encode enchantment choices. */
final class DraconicVersion {
    private DraconicVersion() {}

    static void bind(MenuType<?> type) {
        SaltsInventoryCompatibilityForge.ITEM_SLOTS.bind(type);
    }

    static ResourceLocation channel(String path) {
        return ResourceIds.parse("salts_inventory_compat:draconic/" + path);
    }

    static MCDataByteBuf request(ByteBuf buffer, Player owner) {
        return new MCDataByteBuf(buffer);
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
