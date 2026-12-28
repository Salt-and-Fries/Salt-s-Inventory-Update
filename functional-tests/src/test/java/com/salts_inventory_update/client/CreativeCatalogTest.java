package com.salts_inventory_update.client;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;

import static org.junit.jupiter.api.Assertions.*;

final class CreativeCatalogTest {
    @BeforeAll
    static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    @Test
    void orderedSetsAndListsKeepTheSameLastRowAndIsolateRendererAndHoverChanges() {
        var items = IntStream.rangeClosed(1, 47).mapToObj(n -> new ItemStack(Items.DIRT, n)).toList();
        for (var catalog : List.of(items, new LinkedHashSet<>(items))) {
            var first = CreativeCatalog.copyViewport(catalog, 0, 45);
            assertEquals(45, first.length);
            assertEquals(45, first[44].getCount());
            var last = CreativeCatalog.copyViewport(catalog, 45, 45);
            assertEquals(2, last.length);
            assertEquals(46, last[0].getCount());
            assertEquals(47, last[1].getCount());
            last[0].setCount(1);
            var hit = CreativeCatalog.itemAt(CreativeModeTabs.searchTab(), "dirt", catalog, 45).stack();
            assertEquals(46, hit.getCount());
            hit.setCount(2);
            assertEquals(46, items.get(45).getCount());
        }
    }

    @Test
    void categorySelectionsStayLocalReuseNativeOrderAndInvalidateOnReload() {
        class Selector implements DesktopBuiltinAttachment {
            Set<Item> items;
            @Override public Set<Item> creativeCategoryFilter(CreativeModeTab tab) { return items; }
        }
        var tab = CreativeModeTabs.getDefaultTab();
        var first = new Selector();
        var second = new Selector();
        List<DesktopBuiltinAttachment> controls = List.of(first, new DesktopBuiltinAttachment() {}, second);
        var selection = new CreativeCatalog.Selection();
        var dirt = new ItemStack(Items.DIRT, 4);
        var sand = new ItemStack(Items.SAND);
        var source = new LinkedHashSet<>(List.of(dirt, ItemStack.EMPTY, new ItemStack(Items.DIRT), sand));
        assertSame(source, selection.select(controls, tab, source));
        first.items = Set.of(Items.SAND, Items.DIRT, Items.OAK_LOG);
        var filtered = selection.select(controls, tab, source);
        assertEquals(List.of(dirt, sand), filtered);
        assertSame(filtered, selection.select(controls, tab, source));
        CreativeCatalog.itemAt(tab, "", filtered, 0).stack().setCount(1);
        assertEquals(4, dirt.getCount());
        second.items = Set.of(Items.SAND, Items.OAK_LOG);
        assertEquals(List.of(sand), selection.select(controls, tab, source));
        first.items = Set.of(Items.DIRT);
        var empty = selection.select(controls, tab, source);
        assertTrue(empty.isEmpty());
        assertEquals(0, CreativeCatalog.copyViewport(empty, 45, 45).length);
        first.items = null;
        assertEquals(List.of(sand), selection.select(controls, tab, source));
        var log = new ItemStack(Items.OAK_LOG);
        var reloaded = List.of(log, dirt, ItemStack.EMPTY, new ItemStack(Items.DIRT));
        assertEquals(List.of(log), selection.select(controls, tab, reloaded));
        second.items = Set.of();
        assertTrue(selection.select(controls, tab, reloaded).isEmpty());
        second.items = null;
        assertSame(reloaded, selection.select(controls, tab, reloaded));
        assertEquals(4, source.size());
        assertSame(source, new CreativeCatalog.Selection().select(List.of(), tab, source));
    }

    @Test
    void catalogScopesNestAndUnwindOnRendererAndOpeningFailures() {
        var trace = new StringBuilder();
        class Scope implements DesktopBuiltinAttachment {
            private final int id;
            Scope(int id) { this.id = id; }
            @Override public Runnable beginCreativeCatalog() {
                trace.append('+').append(id);
                if (id == 3) throw new IllegalStateException("failed to open");
                return () -> trace.append('-').append(id);
            }
        }
        List<DesktopBuiltinAttachment> scopes = List.of(new Scope(1), new DesktopBuiltinAttachment() {}, new Scope(2));
        assertThrows(IllegalArgumentException.class, () ->
            CreativeCatalog.draw(scopes, CreativeModeTab.Type.CATEGORY, () ->
                CreativeCatalog.draw(scopes, CreativeModeTab.Type.SEARCH, () -> {
                    trace.append('x');
                    throw new IllegalArgumentException("broken item renderer");
                })));
        assertEquals("+1+2+1+2x-2-1-2-1", trace.toString());
        trace.setLength(0);
        assertThrows(IllegalStateException.class, () ->
            CreativeCatalog.draw(List.of(new Scope(1), new Scope(3)), CreativeModeTab.Type.SEARCH, () -> fail("no draw")));
        assertEquals("+1+3-1", trace.toString());
        trace.setLength(0);
        CreativeCatalog.draw(scopes, CreativeModeTab.Type.HOTBAR, () -> trace.append('h'));
        CreativeCatalog.draw(scopes, CreativeModeTab.Type.INVENTORY, () -> trace.append('i'));
        CreativeCatalog.draw(List.of(), CreativeModeTab.Type.SEARCH, () -> trace.append('s'));
        assertEquals("his", trace.toString());
    }

    @Test
    void emptyTabAndEndOfResultsNeedNoStack() {
        assertEquals(0, CreativeCatalog.copyViewport(List.of(), 0, 45).length);
        assertEquals(0, CreativeCatalog.copyViewport(List.of(ItemStack.EMPTY), 1, 45).length);
    }
}
