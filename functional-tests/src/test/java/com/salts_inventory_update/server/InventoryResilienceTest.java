package com.salts_inventory_update.server;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.server.SortWindowsTest.TestMenu;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class InventoryResilienceTest {
    private static final long SEED = 0x51_55_2026L;
    private static List<Item> items;
    private ServerPlayer player;
    private Object sessions;
    private Method move;
    private Method sort;

    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
        items = List.of(Items.DIRT, Items.SAND, Items.OAK_LOG, Items.COAL);
    }

    @BeforeEach void setup() throws Exception {
        player = HeadlessFixtures.playerWithInventory();
        sessions = SortWindowsTest.construct("PlayerSessions");
        Class<?> source = Class.forName(DesktopContainerSessions.class.getName() + "$SlotSource");
        move = DesktopContainerSessions.class.getDeclaredMethod("moveSlotStack", ServerPlayer.class,
            sessions.getClass(), source, AbstractContainerMenu.class, List.class, QuickMoveWorkBudget.class,
            boolean.class, boolean.class);
        sort = DesktopContainerSessions.class.getDeclaredMethod("executeInventorySort", ServerPlayer.class,
            sessions.getClass(), AbstractContainerMenu.class, List.class, Comparator.class);
        move.setAccessible(true);
        sort.setAccessible(true);
    }

    private boolean move(TestMenu from, int index, TestMenu to, List<Slot> destinations) throws Exception {
        var source = SortWindowsTest.construct("SlotSource", 0, from, from.getSlot(index), null);
        return (boolean) move.invoke(null, player, sessions, source, to, destinations, new QuickMoveWorkBudget(1_000_000),
            false, false); // Full stack, ordinary quick move, without sort extraction.
    }

    private boolean sort(TestMenu menu) throws Exception {
        Comparator<ItemStack> byKind = Comparator.comparingInt(stack -> items.indexOf(stack.getItem()));
        return (boolean) sort.invoke(null, player, sessions, menu, menu.slots, byKind);
    }

    private static List<ItemStack> snapshot(TestMenu menu) {
        return menu.slots.stream().map(slot -> slot.getItem().copy()).toList();
    }

    private static void checkSlots(TestMenu menu, List<ItemStack> expected, String step) {
        for (int i = 0; i < expected.size(); i++) {
            if (!ItemStack.matches(expected.get(i), menu.getSlot(i).getItem())) {
                fail(step + " slot " + i + " expected " + expected.get(i) + " but found " + menu.getSlot(i).getItem());
            }
        }
    }

    @Test void seededTransfersRespectTargetOrderPartialStacksAndAliases() throws Exception {
        var random = new Random(SEED);
        var windows = List.of(new TestMenu(9), new TestMenu(27), new TestMenu(54), new TestMenu(108));
        for (var menu : windows) {
            for (int i = 0; i < menu.slots.size(); i++) {
                if (random.nextInt(4) != 0) menu.put(i, items.get(random.nextInt(items.size())), 1 + random.nextInt(64));
            }
        }
        var totals = items.stream().map(item -> windows.stream().mapToInt(m -> m.count(item)).sum()).toList();
        int full = 0, partial = 0, refused = 0;
        for (int step = 0; step < 1024; step++) {
            String context = "seed " + SEED + " step " + step;
            TestMenu from = windows.get(random.nextInt(windows.size()));
            TestMenu to = windows.get(random.nextInt(windows.size()));
            int source = random.nextInt(from.slots.size());
            var candidates = new ArrayList<Slot>();
            int size = 1 + random.nextInt(10);
            for (int i = 0; i < size; i++) candidates.add(to.getSlot(random.nextInt(to.slots.size())));
            candidates.add(candidates.get(0));
            if (to == from) candidates.add(from.getSlot(source));

            // Independent reference model on copies. Existing stacks have priority, then
            // empties, preserving the supplied destination order even for noncontiguous slots.
            var origin = snapshot(from);
            var expected = new ArrayList<>(from == to ? origin : snapshot(to));
            var moving = origin.get(source).copy();
            int before = moving.getCount();
            for (boolean empty : new boolean[] {false, true}) {
                for (Slot slot : candidates) {
                    if (moving.isEmpty()) break;
                    if (slot == from.getSlot(source)) continue;
                    var present = expected.get(slot.index);
                    if (present.isEmpty() != empty || !empty && present.getItem() != moving.getItem()) continue;
                    int amount = Math.min(64 - present.getCount(), moving.getCount());
                    expected.set(slot.index, moving.copyWithCount(present.getCount() + amount));
                    moving.shrink(amount);
                }
            }
            int transferred = before - moving.getCount();
            assertEquals(transferred > 0, move(from, source, to, candidates), context);
            if (transferred == 0) refused++;
            else if (moving.isEmpty()) full++;
            else partial++;
            if (from == to) expected.set(source, moving);
            else {
                var expectedSource = new ArrayList<>(origin);
                expectedSource.set(source, moving);
                checkSlots(from, expectedSource, context);
            }
            checkSlots(to, expected, context);
            assertTrue(player.inventoryMenu.getCarried().isEmpty(), context);
        }
        assertTrue(full > 0 && partial > 0 && refused > 0);
        assertEquals(totals, items.stream().map(item -> windows.stream().mapToInt(m -> m.count(item)).sum()).toList());
    }

    @Test void largeMenusSortRepeatedlyAndRejectExcessWorkBeforeMutation() throws Exception {
        var random = new Random(SEED);
        var menu = new TestMenu(512);
        for (int round = 0; round < 4; round++) {
            int[] stock = new int[items.size()];
            for (int i = 0; i < menu.slots.size(); i++) {
                int kind = random.nextInt(items.size());
                int count = 1 + random.nextInt(64);
                menu.put(i, items.get(kind), count);
                stock[kind] += count;
            }
            assertTrue(sort(menu));
            int slot = 0;
            for (int i = 0; i < stock.length; i++) {
                for (int left = stock[i]; left > 0; left -= 64) {
                    var stack = menu.getSlot(slot++).getItem();
                    assertSame(items.get(i), stack.getItem());
                    assertEquals(Math.min(left, 64), stack.getCount());
                }
            }
            while (slot < menu.slots.size()) assertTrue(menu.getSlot(slot++).getItem().isEmpty());
            var sorted = snapshot(menu);
            assertTrue(sort(menu));
            checkSlots(menu, sorted, "resort " + round);
        }

        // Make both operations exceed the work cap by construction. A single partial
        // stack in a mostly empty menu only needs a few verified writes. Here a sort
        // changes every cell and the shift click requires 42 separately verified merges.
        var huge = new TestMenu(com.salts_inventory_update.protocol.DesktopProtocol.MAX_OPEN_SESSION_ITEMS);
        for (int i = 0; i < huge.slots.size(); i++) huge.put(i, Items.DIRT, 63);
        var before = snapshot(huge);
        assertFalse(sort(huge));
        checkSlots(huge, before, "over-budget sort");
        var donor = new TestMenu(1).put(0, Items.DIRT, 42);
        var rejected = assertThrows(InvocationTargetException.class, () -> move(donor, 0, huge, huge.slots));
        assertInstanceOf(IllegalStateException.class, rejected.getCause());
        assertEquals(42, donor.total());
        checkSlots(huge, before, "over-budget shift click");
    }

    @Test void throwingTakeAfterSplitRestoresBothMenusAndCanRetry() throws Exception {
        var failure = new IllegalStateException("mod rejected first take");
        var source = new TestMenu(1).put(0, Items.DIRT, 41);
        var target = new TestMenu(4).put(0, Items.DIRT, 60).put(1, Items.SAND, 13).put(2, Items.DIRT, 61);
        source.slots.set(0, new Slot(source.storage, 0, 0, 0) {
            boolean first = true;
            @Override public void onTake(Player owner, ItemStack stack) {
                if (!first) return;
                first = false;
                assertEquals(41, stack.getCount());
                assertEquals(34, target.getSlot(3).getItem().getCount());
                owner.inventoryMenu.setCarried(new ItemStack(Items.SAND, 5));
                throw failure;
            }
        });
        var before = snapshot(source);
        var destinations = snapshot(target);
        var error = assertThrows(InvocationTargetException.class, () -> move(source, 0, target, target.slots));
        assertSame(failure, error.getCause());
        checkSlots(source, before, "failed take");
        checkSlots(target, destinations, "failed take");
        assertTrue(player.inventoryMenu.getCarried().isEmpty());
        assertTrue(move(source, 0, target, target.slots));
        assertEquals(0, source.total());
        assertEquals(162, target.count(Items.DIRT));
        assertEquals(13, target.count(Items.SAND));
    }
}
