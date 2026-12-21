package com.salts_inventory_update.client;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;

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
    void emptyTabAndEndOfResultsNeedNoStack() {
        assertEquals(0, CreativeCatalog.copyViewport(List.of(), 0, 45).length);
        assertEquals(0, CreativeCatalog.copyViewport(List.of(ItemStack.EMPTY), 1, 45).length);
    }
}
