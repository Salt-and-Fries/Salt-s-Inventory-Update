package com.salts_inventory_update.server;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import com.salts_inventory_update.internal.desktop.AutomaticContainerSources;
import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;

import static org.junit.jupiter.api.Assertions.*;

final class DesktopItemSourceLocksTest {
    @BeforeAll
    static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    private static ServerPlayer player() throws ReflectiveOperationException {
        var player = HeadlessFixtures.playerWithInventory();
        player.setId(4821);
        player.getInventory().setItem(1, new ItemStack(Items.DIRT));
        return player;
    }

    private static AbstractContainerMenu menu(MenuType<?> type) {
        return new AbstractContainerMenu(type, 1) {
            @Override public boolean stillValid(Player player) { return true; }
            @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
        };
    }

    @Test
    void equipmentOpenTracksReturnedStackAndReleasesOnlyItsOwnReservation() throws Exception {
        var owner = player();
        var station = menu(MenuType.CRAFTING);
        var nested = menu(MenuType.CRAFTING);
        var current = new ItemStack[]{new ItemStack(Items.CRAFTING_TABLE)};
        var replacement = current[0].copy();
        var releases = new java.util.concurrent.atomic.AtomicInteger();
        var lease = new DesktopExternalItemSources.Lease() {
            @Override public boolean isValid() { return releases.get() == 0; }
            @Override public void close() { releases.incrementAndGet(); }
        };
        try {
            current[0] = DesktopExternalItemSources.open(owner, "curios:station:1", () -> current[0], lease, () -> {
                DesktopMenuBindings.openFromItem(owner, owner.getInventory().getItem(1), false, () -> {
                    assertNotNull(AutomaticContainerSources.bindOpeningItem(owner, nested));
                    return true;
                });
                assertNotNull(AutomaticContainerSources.bindOpeningItem(owner, station));
                assertNull(AutomaticContainerSources.bindOpeningItem(owner, nested));
                return replacement;
            });
            assertTrue(AutomaticContainerSources.valid(station));
            assertEquals(-1, DesktopMenuBindings.itemSourceSlot(station));
            assertEquals(1, DesktopMenuBindings.itemSourceSlot(nested));
            var filter = DesktopMenuBindings.itemSourceFilter(station, stack -> stack.is(Items.CRAFTING_TABLE));
            assertTrue(filter.test(current[0]));
            assertFalse(filter.test(replacement.copy()));
            assertFalse(DesktopMenuBindings.itemSourceFilter(station, stack -> false).test(replacement));
            current[0] = replacement.copy();
            assertFalse(AutomaticContainerSources.valid(station));
            assertFalse(filter.test(current[0]));
            assertFalse(filter.test(replacement));
            current[0] = replacement;
            assertFalse(filter.test(replacement), "A stale slot cannot be resurrected during native removal");
            assertEquals(0, releases.get());
        } finally {
            AutomaticContainerSources.release(nested);
            AutomaticContainerSources.release(station);
            AutomaticContainerSources.release(station);
        }
        assertEquals(1, releases.get());
        assertTrue(DesktopMenuBindings.itemSourceFilter(station, stack -> true).test(replacement));
    }

    @Test
    void failedOrNativeOpenLeavesNoEquipmentReservationOrPendingSource() throws Exception {
        var owner = player();
        var releases = new java.util.concurrent.atomic.AtomicInteger();
        var lease = new DesktopExternalItemSources.Lease() {
            @Override public boolean isValid() { return true; }
            @Override public void close() { releases.incrementAndGet(); }
        };
        var stack = new ItemStack(Items.CRAFTING_TABLE);
        assertSame(stack, DesktopExternalItemSources.open(owner, "station", () -> stack, lease, () -> stack));
        assertEquals(1, releases.get());
        var failure = new IllegalArgumentException("failed opener");
        assertSame(failure, assertThrows(IllegalArgumentException.class, () ->
                DesktopExternalItemSources.open(owner, "station", () -> stack, lease, () -> { throw failure; })));
        assertSame(failure, assertThrows(IllegalArgumentException.class, () ->
                DesktopExternalItemSources.open(owner, "station", () -> { throw failure; }, lease, () -> stack)));
        assertEquals(3, releases.get());
        assertNull(AutomaticContainerSources.bindOpeningItem(owner, menu(MenuType.CRAFTING)));
        var failed = menu(MenuType.CRAFTING);
        try {
            assertSame(failure, assertThrows(IllegalArgumentException.class, () ->
                    DesktopExternalItemSources.open(owner, "station", () -> stack, lease, () -> {
                        assertNotNull(AutomaticContainerSources.bindOpeningItem(owner, failed));
                        throw failure;
                    })));
            assertFalse(AutomaticContainerSources.valid(failed));
            assertFalse(DesktopMenuBindings.itemSourceFilter(failed, s -> true).test(stack));
            assertEquals(4, releases.get());
        } finally {
            AutomaticContainerSources.release(failed);
        }
        assertEquals(4, releases.get());
    }

    @Test
    void nativeReferencesAndDirectStackMenusShareOnlyTheExactPhysicalOwner() throws Exception {
        var owner = player();
        var inventory = owner.getInventory();
        inventory.setItem(2, inventory.getItem(1).copy());
        var backing = inventory.getItem(2);
        class Grid extends AbstractContainerMenu implements DesktopNativeItemSource {
            // A different live stack on the menu must not override the declared reference.
            final ItemStack other = inventory.getItem(1);
            Grid() { super(MenuType.CRAFTING, 1); }
            @Override public ItemStack desktopSourceItem(ServerPlayer player) { return player.getInventory().getItem(2); }
            @Override public boolean stillValid(Player player) { return true; }
            @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
        }
        var grid = new Grid();
        var editor = new AbstractContainerMenu(MenuType.CRAFTING, 2) {
            final ItemStack direct = backing;
            @Override public boolean stillValid(Player player) { return true; }
            @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
        };
        var copy = new Grid() {
            @Override public ItemStack desktopSourceItem(ServerPlayer player) { return backing.copy(); }
        };
        var provider = new net.minecraft.world.SimpleMenuProvider((id, inv, p) -> grid,
                net.minecraft.network.chat.Component.empty());
        try {
            String key = AutomaticContainerSources.bind(owner, grid, provider);
            assertNotNull(key);
            assertEquals(2, DesktopMenuBindings.itemSourceSlot(grid));
            assertFalse(DesktopItemSources.isInventorySlotLocked(owner, 1));
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 2));
            assertNull(AutomaticContainerSources.bind(owner, copy, provider));
            assertEquals(key, AutomaticContainerSources.bind(owner, editor, provider));
            AutomaticContainerSources.release(grid);
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 2));
            inventory.setItem(2, backing.copy());
            assertFalse(AutomaticContainerSources.valid(editor));
        } finally {
            AutomaticContainerSources.release(grid);
            AutomaticContainerSources.release(editor);
            AutomaticContainerSources.release(copy);
        }
        assertFalse(DesktopItemSources.hasLockedSourceInRange(owner, 0, 3));
    }

    @Test
    void externalSlotSurvivesReplacementAndRollsBackFailedRegistration() throws Exception {
        var owner = player();
        var type = HeadlessFixtures.menuType();
        var active = new java.util.concurrent.atomic.AtomicInteger();
        var available = new java.util.concurrent.atomic.AtomicBoolean(true);
        DesktopExternalItemSources.register(type, (p, m) -> {
            assertSame(owner, p);
            active.incrementAndGet();
            return new DesktopExternalItemSources.Lease() {
                @Override public boolean isValid() { return available.get(); }
                @Override public void close() { active.decrementAndGet(); }
            };
        });
        var failure = new IllegalStateException("missing accessory");
        assertSame(failure, assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("test", () -> {
            DesktopExternalItemSources.register(type, (p, m) -> { throw failure; });
            DesktopItemSourceLocks.acquire(owner, menu(type));
        })));
        assertEquals(0, active.get());
        DesktopItemSources.register(type, (p, m) -> null);
        var first = DesktopItemSourceLocks.acquire(owner, menu(type));
        try (var replacement = DesktopItemSourceLocks.acquire(owner, menu(type))) {
            assertEquals(2, active.get());
            assertFalse(DesktopItemSources.isInventorySlotLocked(owner, 1));
            first.close();
            first.close();
            assertEquals(1, active.get());
            assertFalse(first.isValid());
            assertTrue(replacement.isValid());
            available.set(false);
            assertFalse(replacement.isValid());
        }
        assertEquals(0, active.get());
        DesktopItemSources.register(type, (p, m) -> new DesktopItemSources.Source(1, "bag", p.getInventory().getItem(1)));
        try (var vanilla = DesktopItemSourceLocks.acquire(owner, menu(type))) {
            assertTrue(vanilla.isValid());
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 1));
            assertEquals(0, active.get());
        }
    }

    @Test
    void equalEntityIdsDoNotShareLeasesAndClosingTwiceIsSafe() throws Exception {
        var owner = player();
        var other = player();
        assertEquals(owner.getId(), other.getId());
        var type = HeadlessFixtures.menuType();
        DesktopItemSources.register(type, (p, m) -> new DesktopItemSources.Source(1, "bag", p.getInventory().getItem(1)));
        var first = DesktopItemSourceLocks.acquire(owner, menu(type));
        try (var second = DesktopItemSourceLocks.acquire(owner, menu(type))) {
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 1));
            assertFalse(DesktopItemSources.isInventorySlotLocked(other, 1));
            first.close();
            first.close();
            assertTrue(DesktopItemSources.hasLockedSourceInRange(owner, 1, 2));
            owner.getInventory().setItem(1, new ItemStack(Items.SAND));
            assertFalse(DesktopItemSources.isInventorySlotLocked(owner, 1));
            owner.getInventory().setItem(1, new ItemStack(Items.DIRT));
        } finally {
            first.close();
        }
        assertFalse(DesktopItemSources.isInventorySlotLocked(owner, 1));
    }

    @Test
    void failedRegistrationRestoresThePriorResolverAndResolverErrorsAbortOpening() throws Exception {
        var owner = player();
        var type = HeadlessFixtures.menuType();
        var menu = menu(type);
        var failure = new IllegalStateException("unavailable backing inventory");
        DesktopItemSources.register(type, (p, m) -> { throw failure; });
        assertThrows(IllegalArgumentException.class, () -> DesktopRegistrationScope.run("test", () -> {
            DesktopItemSources.register(type, (p, m) -> null);
            DesktopItemSourceLocks.acquire(owner, menu).close();
            throw new IllegalArgumentException("rollback");
        }));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> DesktopItemSourceLocks.acquire(owner, menu)));
        assertFalse(DesktopItemSources.isInventorySlotLocked(owner, 1));
    }

    @Test
    void aThrowingMatcherKeepsTheSlotProtectedWithOneDiagnosticUntilRelease() throws Exception {
        var owner = player();
        var type = HeadlessFixtures.menuType();
        var failure = new IllegalStateException("bad matcher");
        DesktopItemSources.register(type, (p, m) -> new DesktopItemSources.Source(1, "bag", p.getInventory().getItem(1),
            stack -> { throw failure; }));
        try (var lease = DesktopItemSourceLocks.acquire(owner, menu(type))) {
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 1));
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 1));
            assertEquals(1, DesktopDiagnostics.snapshot().stream().filter(event -> event.cause() == failure).count());
        }
        assertFalse(DesktopItemSources.isInventorySlotLocked(owner, 1));
    }

    @Test
    void nativeItemHostsAreProtectedDuringPickupAndRecipeMatchingUntilReplaced() throws Exception {
        var owner = player();
        var other = player();
        var backing = owner.getInventory().getItem(1);
        var menu = new AbstractContainerMenu(HeadlessFixtures.menuType(), 2) {
            final ItemStack host = backing;
            @Override public boolean stillValid(Player player) { return true; }
            @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
        };
        try {
            assertNotNull(AutomaticContainerSources.bind(owner, menu, null));
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 1));
            assertTrue(DesktopItemSources.hasLockedSourceInRange(owner, 1, 2));
            assertFalse(DesktopItemSources.hasLockedSourceInRange(owner, 0, 1));
            assertFalse(DesktopItemSources.hasLockedSourceInRange(other, 1, 2));
            assertTrue(DesktopItemSources.matchesLockedSource(owner, backing.copyWithCount(12)));
            assertFalse(DesktopItemSources.matchesLockedSource(owner, new ItemStack(Items.SAND)));
            assertTrue(DesktopItemSources.anyLockedSourceMatches(owner, candidate -> {
                assertTrue(candidate.is(Items.DIRT));
                candidate.shrink(1);
                return true;
            }));
            assertEquals(1, backing.getCount(), "Recipe predicates must receive copies");
            owner.getInventory().setItem(1, backing.copy());
            assertFalse(AutomaticContainerSources.valid(menu));
            assertFalse(DesktopItemSources.anyLockedSourceMatches(owner, candidate -> true));
            owner.getInventory().setItem(1, backing);
        } finally {
            AutomaticContainerSources.release(menu);
        }
        assertFalse(DesktopItemSources.hasLockedSourceInRange(owner, 1, 2));
        assertFalse(DesktopItemSources.matchesLockedSource(owner, backing));
    }

    @Test
    void portableOpenProtectsOnlyTheUsedCopyAndTracksTheNativeReplacement() throws Exception {
        var owner = player();
        var inventory = owner.getInventory();
        ItemStack used = inventory.getItem(1).copy();
        inventory.setItem(2, used);
        var session = menu(MenuType.CRAFTING);
        try {
            ItemStack replacement = DesktopMenuBindings.openFromItem(owner, used, ItemStack.EMPTY, () -> {
                assertNotNull(AutomaticContainerSources.bindOpeningItem(owner, session));
                assertNull(AutomaticContainerSources.bindOpeningItem(owner, menu(MenuType.CRAFTING)));
                return used.copy();
            });
            inventory.setItem(2, replacement);
            assertEquals(2, DesktopMenuBindings.itemSourceSlot(session));
            assertTrue(AutomaticContainerSources.valid(session));
            assertFalse(DesktopItemSources.isInventorySlotLocked(owner, 1));
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 2));
            assertSame(replacement, DesktopMenuBindings.openFromItem(owner, replacement, replacement,
                    () -> { throw new AssertionError("Duplicate activation"); }));
            inventory.setItem(2, replacement.copy());
            assertFalse(AutomaticContainerSources.valid(session), "An equal stack cannot take over a live menu");
        } finally {
            AutomaticContainerSources.release(session);
        }
        assertEquals(-1, DesktopMenuBindings.itemSourceSlot(session));
        assertFalse(DesktopItemSources.hasLockedSourceInRange(owner, 0, 3));
    }

    @Test
    void nestedFailedUseRestoresTheOuterSourceAndNeverClaimsAnotherPlayer() throws Exception {
        var owner = player();
        var other = player();
        var session = menu(MenuType.CRAFTING);
        var stack = owner.getInventory().getItem(1);
        try {
            DesktopMenuBindings.openFromItem(owner, stack, stack, () -> {
                assertThrows(IllegalStateException.class, () -> DesktopMenuBindings.openFromItem(
                        other, other.getInventory().getItem(1), ItemStack.EMPTY,
                        () -> { throw new IllegalStateException("Opening failed"); }));
                assertNull(AutomaticContainerSources.bindOpeningItem(other, menu(MenuType.CRAFTING)));
                assertNotNull(AutomaticContainerSources.bindOpeningItem(owner, session));
                return stack;
            });
            assertTrue(AutomaticContainerSources.valid(session));
            assertNull(AutomaticContainerSources.bindOpeningItem(owner, menu(MenuType.CRAFTING)));
        } finally {
            AutomaticContainerSources.release(session);
        }
    }

    @Test
    void extensionMatchersRunOutsideTheLeaseMonitor() throws Exception {
        var owner = player();
        var type = HeadlessFixtures.menuType();
        DesktopItemSources.register(type, (p, m) -> new DesktopItemSources.Source(1, "bag", p.getInventory().getItem(1),
            stack -> {
                assertFalse(Thread.holdsLock(DesktopItemSourceLocks.class));
                return stack.is(Items.DIRT);
            }));
        try (var lease = DesktopItemSourceLocks.acquire(owner, menu(type))) {
            assertTrue(DesktopItemSources.isInventorySlotLocked(owner, 1));
            assertTrue(DesktopItemSources.matchesLockedSource(owner, new ItemStack(Items.DIRT)));
            assertTrue(DesktopItemSources.anyLockedSourceMatches(owner, item -> item.is(Items.DIRT)));
        }
    }

    @Test
    void recipePredicateCanReleaseLeasesWithoutInvalidatingItsIteration() throws Exception {
        var owner = player();
        owner.getInventory().setItem(2, new ItemStack(Items.SAND));
        var a = HeadlessFixtures.menuType();
        var b = HeadlessFixtures.menuType();
        DesktopItemSources.register(a, (p, m) -> new DesktopItemSources.Source(1, "one", p.getInventory().getItem(1)));
        DesktopItemSources.register(b, (p, m) -> new DesktopItemSources.Source(2, "two", p.getInventory().getItem(2)));
        try (var first = DesktopItemSourceLocks.acquire(owner, menu(a));
             var second = DesktopItemSourceLocks.acquire(owner, menu(b))) {
            assertFalse(DesktopItemSources.anyLockedSourceMatches(owner, candidate -> {
                assertFalse(Thread.holdsLock(DesktopItemSourceLocks.class));
                first.close();
                second.close();
                return false;
            }));
        }
        assertFalse(DesktopItemSources.hasLockedSourceInRange(owner, 1, 3));
    }
}
