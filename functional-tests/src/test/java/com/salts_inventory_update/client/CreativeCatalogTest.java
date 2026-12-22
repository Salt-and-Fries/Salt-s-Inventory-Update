package com.salts_inventory_update.client;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.CreativeModeTab;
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
            var hit = CreativeCatalog.copyAt(catalog, 45);
            assertEquals(46, hit.getCount());
            hit.setCount(2);
            assertEquals(46, items.get(45).getCount());
        }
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
