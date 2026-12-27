package com.salts_inventory_update.client;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.api.client.desktop.DesktopCreativeCategory;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

class CreativeCategorySearchTest {
    @Test void publisherOrderIsScopedAndRebuiltOnlyWhenItsInputsChange() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        com.salts_inventory_update.functionaltest.HeadlessItemDefaults.bindStackCapacity();
        var tab = CreativeModeTabs.allTabs().stream().filter(t -> t.getType() == CreativeModeTab.Type.CATEGORY)
                .findFirst().orElseThrow();
        var key = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).orElseThrow();
        var source = List.of(new ItemStack(Blocks.STONE), new ItemStack(Blocks.COBBLESTONE));
        var selection = new CreativeCatalog.Selection();
        class Order implements DesktopCreativeCategory {
            int state, draws;
            @Override public int controlsWidth() { return 30; }
            @Override public int orderState() { return state; }
            @Override public void reorder(List<ItemStack> items) {
                draws++;
                if (state == 1) java.util.Collections.reverse(items);
            }
        }
        var owner = new Order();
        var subscription = DesktopCreativeCategory.register(key, owner);
        try {
            assertSame(owner, CreativeCatalog.category(tab));
            assertNull(CreativeCatalog.category(CreativeModeTabs.searchTab()));
            assertEquals(30, CreativeCatalog.controlsWidth(tab));
            assertTrue(CreativeCatalog.hasSearchBox(tab));
            assertFalse(CreativeCatalog.nativeSearchBox(tab));
            var other = CreativeModeTabs.allTabs().stream()
                    .filter(t -> t != tab && t.getType() == CreativeModeTab.Type.CATEGORY).findFirst().orElseThrow();
            var otherKey = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(other).orElseThrow();
            assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("optional-order", () -> {
                DesktopCreativeCategory.register(otherKey, new Order());
                assertTrue(CreativeCatalog.hasSearchBox(other));
                DesktopCreativeCategory.register(key, new Order());
            }));
            assertFalse(CreativeCatalog.hasSearchBox(other));
            assertNull(CreativeCatalog.category(other));
            assertSame(owner, CreativeCatalog.category(tab));
            CreativeCatalog.installCategorySearch(new CreativeCatalog.CategorySearch() {
                @Override public boolean supports(CreativeModeTab candidate) { return candidate == tab; }
                @Override public List<ItemStack> find(CreativeModeTab candidate, String text, boolean tags) {
                    return source;
                }
            });
            assertTrue(CreativeCatalog.nativeSearchBox(tab));
            var natural = selection.category(tab, "stone", owner);
            for (int i = 0; i < 100; i++) assertSame(natural, selection.category(tab, "stone", owner));
            assertEquals(1, owner.draws);
            owner.state = 1;
            assertEquals(List.of(source.get(1), source.get(0)), selection.category(tab, "stone", owner));
            assertEquals(source, natural);
            assertEquals(2, owner.draws);
            selection.category(tab, "#stone", owner);
            assertEquals(3, owner.draws);
            CreativeCatalog.rebuilt();
            selection.category(tab, "#stone", owner);
            assertEquals(4, owner.draws);
            subscription.close();
            try (var replacement = DesktopCreativeCategory.register(key, owner)) {
                subscription.close();
                assertSame(owner, CreativeCatalog.category(tab));
            }
        } finally {
            subscription.close();
            CreativeCatalog.installCategorySearch(null);
        }
        assertFalse(CreativeCatalog.hasSearchBox(tab));
        assertEquals(0, CreativeCatalog.controlsWidth(tab));
    }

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
