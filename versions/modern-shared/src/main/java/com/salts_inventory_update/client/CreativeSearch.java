package com.salts_inventory_update.client;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** The desktop can be the first Creative screen to publish this session's tab contents. */
final class CreativeSearch {
    private CreativeSearch() {}

    static void rebuilt(Minecraft client) {
        var connection = client.getConnection();
        if (client.level == null || connection == null) return;
        // Match CreativeModeInventoryScreen. Search includes variants described only in tooltips.
        var items = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
        var trees = connection.searchTrees();
        trees.updateCreativeTooltips(client.level.registryAccess(), items);
        trees.updateCreativeTags(items);
        CreativeCatalog.rebuilt();
    }

    static Collection<ItemStack> find(@Nullable Minecraft client, String text) {
        if (text.isBlank()) return CreativeModeTabs.searchTab().getDisplayItems();
        var connection = client == null ? null : client.getConnection();
        if (connection == null) return List.of();
        String query = text.trim().toLowerCase(Locale.ROOT);
        var trees = connection.searchTrees();
        return query.startsWith("#") ? trees.creativeTagSearch().search(query.substring(1))
                                     : trees.creativeNameSearch().search(query);
    }
}
