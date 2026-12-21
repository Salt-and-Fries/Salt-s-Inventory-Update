package com.salts_inventory_update.server;

import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.server.SortWindowsTest.TestMenu;
import java.util.List;
import java.util.Random;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class RecipeResilienceTest {
    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    private static RecipeTransfer.Simulation cook(TestMenu storage, TestMenu furnace) {
        return RecipeTransfer.cook(storage.slots, furnace.getSlot(0), furnace.getSlot(1), true, true,
            stack -> stack.is(Items.OAK_LOG) || stack.is(Items.SAND),
            stack -> stack.is(Items.OAK_LOG) || stack.is(Items.COAL));
    }

    private static boolean canCook(TestMenu storage) {
        int logs = storage.count(Items.OAK_LOG);
        int sand = storage.count(Items.SAND);
        int coal = storage.count(Items.COAL);
        return logs + sand > 0 && logs + coal > 0 && logs + sand + coal > 1;
    }

    // Each target must use one alternative for the entire batch. Only the log
    // can satisfy either target, so there are exactly four candidate assignments.
    private static int maximum(int logs, int sand, int coal, int left, int right, int limit) {
        int bothLogs = logs / (left + right);
        int logsCoal = Math.min(logs / left, coal / right);
        int sandLogs = Math.min(sand / left, logs / right);
        int sandCoal = Math.min(sand / left, coal / right);
        return Math.min(limit, Math.max(Math.max(bothLogs, logsCoal), Math.max(sandLogs, sandCoal)));
    }

    private static List<Integer> totals(List<TestMenu> menus) {
        return List.of(Items.OAK_LOG, Items.SAND, Items.COAL, Items.DIRT).stream()
            .map(item -> menus.stream().mapToInt(menu -> menu.count(item)).sum()).toList();
    }

    @Test void competingCraftAndCookPreviewsConserveEveryVariantAcrossNestedRollbacks() {
        long seed = 0x5A17C00FL;
        var random = new Random(seed);
        var storage = new TestMenu(8);
        var grid = new TestMenu(3);
        var furnace = new TestMenu(2);
        var menus = List.of(storage, grid, furnace);
        var slots = menus.stream().flatMap(menu -> menu.slots.stream()).toList();
        int noRecipe = 0, stale = 0, cooked = 0, noFuelOrInput = 0;
        for (int round = 0; round < 256; round++) {
            String context = "seed " + seed + " round " + round;
            int logs = random.nextInt(10), sand = random.nextInt(10), coal = random.nextInt(10);
            int left = random.nextInt(4) + 1, right = random.nextInt(4) + 1, limit = random.nextInt(8) + 1;
            int expected = maximum(logs, sand, coal, left, right, limit);
            storage.put(0, Items.OAK_LOG, logs / 2).put(1, Items.SAND, sand)
                .put(2, Items.COAL, coal).put(3, Items.OAK_LOG, logs - logs / 2);
            grid.put(2, Items.DIRT, random.nextInt(64) + 1);
            var before = slots.stream().map(slot -> slot.getItem().copy()).toList();
            var inventory = totals(menus);
            var preview = cook(storage, furnace);
            assertEquals(canCook(storage), preview != null, context);

            var craft = RecipeTransfer.simulate(null, grid.slots, List.of(
                new RecipeTransfer.Requirement(grid.getSlot(0), List.of(
                    new ItemStack(Items.OAK_LOG, left), new ItemStack(Items.SAND, left))),
                new RecipeTransfer.Requirement(grid.getSlot(1), List.of(
                    new ItemStack(Items.OAK_LOG, right), new ItemStack(Items.COAL, right)))),
                storage.slots, true, limit);
            assertEquals(expected > 0, craft != null, context);
            if (craft == null) {
                noRecipe++;
            } else {
                assertTrue(craft.commit(), context);
                var first = grid.getSlot(0).getItem();
                var second = grid.getSlot(1).getItem();
                assertTrue(first.is(Items.OAK_LOG) || first.is(Items.SAND), context);
                assertTrue(second.is(Items.OAK_LOG) || second.is(Items.COAL), context);
                assertEquals(expected * left, first.getCount(), context);
                assertEquals(expected * right, second.getCount(), context);
                assertFalse(grid.getSlot(2).hasItem(), context);
                if (preview != null) {
                    assertFalse(preview.commit(), context);
                    preview.restore();
                    stale++;
                }
                assertEquals(inventory, totals(menus), context);
            }

            var cooking = cook(storage, furnace);
            assertEquals(canCook(storage), cooking != null, context);
            if (cooking == null) {
                noFuelOrInput++;
            } else {
                assertTrue(cooking.commit(), context);
                var input = furnace.getSlot(0).getItem();
                var fuel = furnace.getSlot(1).getItem();
                assertTrue(input.is(Items.OAK_LOG) || input.is(Items.SAND), context);
                assertTrue(fuel.is(Items.OAK_LOG) || fuel.is(Items.COAL), context);
                assertEquals(1, input.getCount(), context);
                assertEquals(1, fuel.getCount(), context);
                assertEquals(inventory, totals(menus), context);
                cooking.restore();
                cooked++;
            }
            if (craft != null) craft.restore();
            for (int i = 0; i < slots.size(); i++) {
                assertTrue(ItemStack.matches(before.get(i), slots.get(i).getItem()), context + " slot " + i);
            }
        }
        assertTrue(noRecipe > 0 && stale > 0 && cooked > 0 && noFuelOrInput > 0);
    }
}
