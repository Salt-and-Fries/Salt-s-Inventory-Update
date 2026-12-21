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

import com.salts_inventory_update.api.desktop.DesktopItemSources;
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
