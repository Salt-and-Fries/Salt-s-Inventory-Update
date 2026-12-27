package com.salts_inventory_update.client;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

class CreativeCategorySearchTest {
    @Test void categoryNamesAndTagsUseTheirOwnIndexesAndNeverBorrowGlobalText() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var tabs = CreativeModeTabs.allTabs().stream().filter(tab -> tab.getType() == CreativeModeTab.Type.CATEGORY).toList();
        var first = tabs.get(0);
        var second = tabs.get(1);
        var plain = tabs.get(2);
        var global = CreativeModeTabs.searchTab();
        assertTrue(CreativeCatalog.hasSearchBox(global));
        assertFalse(CreativeCatalog.hasSearchBox(first));
        var calls = new ArrayList<String>();
        var queries = new CreativeCatalog.Queries();
        CreativeCatalog.installCategorySearch(new CreativeCatalog.CategorySearch() {
            public boolean supports(CreativeModeTab tab) { return tab == first || tab == second; }
            public List<ItemStack> find(CreativeModeTab tab, String query, boolean tags) {
                assertSame(first, tab);
                calls.add((tags ? "tag " : "name ") + query);
                return List.of();
            }
            public void rebuild() { calls.add("refresh"); }
        });
        try {
            assertTrue(CreativeCatalog.hasSearchBox(first));
            assertFalse(CreativeCatalog.hasSearchBox(plain));
            var name = Component.literal("Boat");
            var tooltip = new ArrayList<Component>(List.of(name));
            var inCategory = new CreativeItem(first, "boat", ItemStack.EMPTY);
            assertEquals(0, inCategory.insertCatalogLabels(tooltip, CreativeCatalog::hasSearchBox, true, first));
            var inSearch = new CreativeItem(global, "boat", ItemStack.EMPTY);
            assertEquals(1, inSearch.insertCatalogLabels(tooltip, CreativeCatalog::hasSearchBox, true, first));
            assertEquals(List.of(name), tooltip);
            queries.remember(global, "echo");
            assertEquals("", queries.forTab(first));
            queries.remember(first, "boat");
            assertEquals("boat", queries.forTab(first));
            assertEquals("", queries.forTab(second));
            assertEquals("echo", queries.forTab(global));
            queries.remember(second, "torch");
            assertEquals("", queries.forTab(first));
            assertEquals("echo", queries.forTab(global));
            assertEquals(first.getDisplayItems(), CreativeCatalog.categoryItems(first, "   "));
            assertEquals(plain.getDisplayItems(), CreativeCatalog.categoryItems(plain, "echo"));
            CreativeCatalog.rebuilt();
            CreativeCatalog.categoryItems(first, "  BOAT ");
            CreativeCatalog.categoryItems(first, " #MineCraft:Logs ");
            assertEquals(List.of("refresh", "name boat", "tag minecraft:logs"), calls);
            queries.remember(null, "");
            assertEquals("", queries.forTab(second));
            assertEquals("", queries.forTab(global));
        } finally {
            CreativeCatalog.installCategorySearch(null);
        }
        assertFalse(CreativeCatalog.hasSearchBox(first));
    }
}
