package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataByteBuf;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityNeoForge;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

/** Publisher versions differ in how they encode enchantment choices. */
final class DraconicVersion {
    private DraconicVersion() {}

    static void bind(MenuType<?> type) {
        SaltsInventoryCompatibilityNeoForge.ITEM_SLOTS.bind(type);
    }

    static ResourceLocation channel(String path) {
        return ResourceLocation.parse("salts_inventory_compat:draconic/" + path);
    }

    static MCDataByteBuf request(ByteBuf buffer, Player owner) {
        return new MCDataByteBuf(buffer, owner.registryAccess());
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
