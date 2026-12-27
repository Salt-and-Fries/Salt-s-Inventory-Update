package com.salts_inventory_update.client;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

final class CreativeSearch {
    private CreativeSearch() {}

    static Collection<ItemStack> find(@Nullable Minecraft client, String text) {
        // In 1.20.1 the tab rebuild itself updates the client search registry.
        if (text.isBlank()) return CreativeModeTabs.searchTab().getDisplayItems();
        if (client == null) return List.of();
        String query = text.trim().toLowerCase(Locale.ROOT);
        boolean tags = query.startsWith("#");
        var index = tags ? SearchRegistry.CREATIVE_TAGS : SearchRegistry.CREATIVE_NAMES;
        return client.getSearchTree(index).search(tags ? query.substring(1) : query);
    }
}
