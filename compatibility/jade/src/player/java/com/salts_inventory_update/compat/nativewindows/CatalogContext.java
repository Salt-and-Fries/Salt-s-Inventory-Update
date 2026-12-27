package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;

final class CatalogContext {
    static Item.TooltipContext create(Minecraft mc) {
        return Item.TooltipContext.of(mc.level, mc.player);
    }
}
