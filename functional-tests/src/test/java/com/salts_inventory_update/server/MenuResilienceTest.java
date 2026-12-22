package com.salts_inventory_update.server;

import com.mojang.authlib.GameProfile;
import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.UUID;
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

import static org.junit.jupiter.api.Assertions.*;

final class MenuResilienceTest {
    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    static class ExternalMenu extends AbstractContainerMenu {
        int removals;
        RuntimeException removalFailure;
        boolean ignoreCursorClear;

        ExternalMenu(MenuType<?> type, int id) {
            super(type, id);
        }
        @Override public void setCarried(ItemStack stack) {
            if (!ignoreCursorClear || !stack.isEmpty()) super.setCarried(stack);
        }
        @Override public void removed(Player player) {
            removals++;
            assertTrue(getCarried().isEmpty(), "A mirrored cursor must never be settled by removed()");
            if (removalFailure != null) throw removalFailure;
        }
        @Override public boolean stillValid(Player player) { return true; }
        @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    }

    /** Real menu lifetimes with no transport. The menu id identifies its backing inventory slot. */
    static final class Sessions {
        final ServerPlayer player;
        final Object owner;
        final MenuType<ExternalMenu> type = HeadlessFixtures.menuType();
        final Map<Integer, Object> registered;

        @SuppressWarnings("unchecked")
        Sessions() throws Exception {
            player = HeadlessFixtures.playerWithInventory();
            var profile = Player.class.getDeclaredField("gameProfile");
            profile.setAccessible(true);
            profile.set(player, new GameProfile(new UUID(0, 123), "Fixture"));
            owner = SortWindowsTest.construct("PlayerSessions");
            var entries = owner.getClass().getDeclaredField("sessions");
            entries.setAccessible(true);
            registered = (Map<Integer, Object>) entries.get(owner);
            DesktopItemSources.register(type, (p, menu) -> new DesktopItemSources.Source(menu.containerId,
                "bag-" + menu.containerId, p.getInventory().getItem(menu.containerId)));
            for (int i = 1; i <= 3; i++) player.getInventory().setItem(i, new ItemStack(Items.OAK_LOG));
        }

        // 1.20.1 sends network authorization before installing a synchronizer.
        // Start its teardown scenarios with the session and lease already acquired.
        ExternalMenu opened(int id) throws Exception {
            return opened(new ExternalMenu(type, id));
        }

        ExternalMenu opened(ExternalMenu menu) throws Exception {
            int id = menu.containerId;
            var session = HeadlessFixtures.serverSession(id, menu);
            var lock = session.getClass().getDeclaredField("sourceLock");
            lock.setAccessible(true);
            lock.set(session, DesktopItemSourceLocks.acquire(player, menu));
            registered.put(id, session);
            assertTrue(DesktopItemSources.isInventorySlotLocked(player, id));
            return menu;
        }

        void closeAll() throws Exception {
            var close = owner.getClass().getDeclaredMethod("closeAll", ServerPlayer.class, boolean.class);
            close.setAccessible(true);
            close.invoke(owner, player, false);
        }

        void verifyClosed() {
            assertTrue(registered.isEmpty());
            assertFalse(DesktopItemSources.hasLockedSourceInRange(player, 1, 4));
        }
    }

    @Test void invalidatedExternalItemRejectsFurtherUseAndReleasesOnBulkShutdown() throws Exception {
        var sessions = new Sessions();
        var active = new java.util.concurrent.atomic.AtomicInteger();
        var valid = new java.util.concurrent.atomic.AtomicBoolean(true);
        DesktopItemSources.register(sessions.type, (p, m) -> null);
        DesktopExternalItemSources.register(sessions.type, (p, m) -> {
            active.incrementAndGet();
            return new DesktopExternalItemSources.Lease() {
                @Override public boolean isValid() { return valid.get(); }
                @Override public void close() { active.decrementAndGet(); }
            };
        });
        var menu = new ExternalMenu(sessions.type, 1);
        var session = HeadlessFixtures.serverSession(1, menu);
        var lock = session.getClass().getDeclaredField("sourceLock");
        lock.setAccessible(true);
        lock.set(session, DesktopItemSourceLocks.acquire(sessions.player, menu));
        sessions.registered.put(1, session);
        var check = session.getClass().getDeclaredMethod("stillValid", ServerPlayer.class);
        check.setAccessible(true);
        assertEquals(true, check.invoke(session, sessions.player));
        valid.set(false);
        assertTrue(menu.stillValid(sessions.player));
        assertEquals(false, check.invoke(session, sessions.player));
        assertEquals(1, active.get());
        sessions.closeAll();
        sessions.verifyClosed();
        assertEquals(1, menu.removals);
        assertEquals(0, active.get());
    }

    @Test void allMenusAndLocksAreReleasedWhenMultipleRemovalHooksThrow() throws Exception {
        var sessions = new Sessions();
        var first = sessions.opened(1);
        var second = sessions.opened(2);
        var third = sessions.opened(3);
        first.removalFailure = new IllegalStateException("first removal");
        second.removalFailure = new IllegalArgumentException("second removal");
        var cursor = new ItemStack(Items.SAND, 6);
        sessions.player.inventoryMenu.setCarried(cursor.copy());
        first.setCarried(cursor.copy());
        third.setCarried(cursor.copy());

        var error = assertThrows(InvocationTargetException.class, sessions::closeAll);
        assertSame(first.removalFailure, error.getCause());
        assertArrayEquals(new Throwable[]{second.removalFailure}, first.removalFailure.getSuppressed());
        sessions.verifyClosed();
        assertTrue(ItemStack.matches(cursor, sessions.player.inventoryMenu.getCarried()));
        sessions.closeAll();
        assertEquals(1, first.removals);
        assertEquals(1, second.removals);
        assertEquals(1, third.removals);
    }

    @Test void refusingToClearACursorNeverSettlesTheSameCarriedStackTwice() throws Exception {
        var sessions = new Sessions();
        var refusing = sessions.opened(1);
        var other = sessions.opened(2);
        var cursor = new ItemStack(Items.DIRT, 13);
        sessions.player.inventoryMenu.setCarried(cursor.copy());
        refusing.setCarried(cursor.copy());
        refusing.ignoreCursorClear = true;

        var error = assertThrows(InvocationTargetException.class, sessions::closeAll);
        assertInstanceOf(IllegalStateException.class, error.getCause());
        sessions.verifyClosed();
        assertTrue(ItemStack.matches(cursor, sessions.player.inventoryMenu.getCarried()));
        assertEquals(0, refusing.removals);
        assertEquals(1, other.removals);
    }

    @Test void discardingAnUnopenedMenuAlsoRejectsARetainedCursorMirror() throws Exception {
        var sessions = new Sessions();
        var menu = new ExternalMenu(sessions.type, 1);
        var cursor = new ItemStack(Items.SAND, 11);
        sessions.player.inventoryMenu.setCarried(cursor.copy());
        menu.setCarried(cursor.copy());
        menu.ignoreCursorClear = true;

        assertThrows(IllegalStateException.class, () -> SessionCleanup.discardUnopened(sessions.player, menu, false));
        assertEquals(0, menu.removals);
        assertTrue(ItemStack.matches(cursor, sessions.player.inventoryMenu.getCarried()));
        sessions.verifyClosed();
    }

    @Test void removalCannotRegisterAnotherSessionDuringBulkTeardown() throws Exception {
        var sessions = new Sessions();
        var cursor = new ItemStack(Items.DIRT, 5);
        sessions.player.inventoryMenu.setCarried(cursor.copy());
        var incoming = new ExternalMenu(sessions.type, 3) {
            @Override public void removed(Player player) {
                assertFalse(sessions.registered.containsKey(3));
                assertFalse(DesktopItemSources.isInventorySlotLocked(player, 3));
                super.removed(player);
            }
        };
        incoming.setCarried(cursor.copy());
        var session = HeadlessFixtures.serverSession(3, incoming);
        var initialize = sessions.owner.getClass().getDeclaredMethod("initialize", ServerPlayer.class, session.getClass());
        initialize.setAccessible(true);
        var original = sessions.opened(new ExternalMenu(sessions.type, 1) {
            @Override public void removed(Player player) {
                super.removed(player);
                assertTrue(DesktopItemSources.isInventorySlotLocked(player, 1));
                assertDoesNotThrow(() -> initialize.invoke(sessions.owner, player, session));
                assertEquals(1, incoming.removals);
            }
        });
        var sibling = sessions.opened(2);

        sessions.closeAll();
        sessions.verifyClosed();
        sessions.closeAll();
        assertEquals(1, original.removals);
        assertEquals(1, sibling.removals);
        assertEquals(1, incoming.removals);
        assertTrue(ItemStack.matches(cursor, sessions.player.inventoryMenu.getCarried()));
    }

    @Test void validationCannotAuthorizeAClosedOrReplacedMenuWithTheSameId() throws Exception {
        var sessions = new Sessions();
        var menu = sessions.opened(new ExternalMenu(sessions.type, 1) {
            @Override public boolean stillValid(Player player) {
                assertDoesNotThrow(sessions::closeAll);
                assertDoesNotThrow(() -> { sessions.opened(1); });
                return true;
            }
        });
        var canClick = sessions.owner.getClass().getDeclaredMethod("canClick", ServerPlayer.class, AbstractContainerMenu.class);
        canClick.setAccessible(true);
        assertEquals(false, canClick.invoke(sessions.owner, sessions.player, menu));
        assertEquals(1, menu.removals);
        assertEquals(false, canClick.invoke(sessions.owner, sessions.player, menu));
        assertEquals(1, sessions.registered.size());
        sessions.closeAll();
        sessions.verifyClosed();
    }

    @Test void retiringDuringValidationOrBroadcastEndsThatMenusTick() throws Exception {
        for (boolean closeDuringValidation : new boolean[] { true, false }) {
            var sessions = new Sessions();
            var menu = sessions.opened(new ExternalMenu(sessions.type, 1) {
                @Override public boolean stillValid(Player player) {
                    if (closeDuringValidation) assertDoesNotThrow(sessions::closeAll);
                    return true;
                }
                @Override public void broadcastChanges() {
                    assertFalse(closeDuringValidation, "Cannot broadcast after validation closed the menu");
                    assertDoesNotThrow(sessions::closeAll);
                }
            });
            Object session = sessions.registered.get(1);
            var handler = session.getClass().getDeclaredField("serverHandler");
            handler.setAccessible(true);
            handler.set(session, new DesktopServerWindowHandler<ExternalMenu, Object>() {
                @Override public void tick(DesktopServerSessionContext<ExternalMenu, Object> context) {
                    fail("Cannot deliver a tick after closing the menu");
                }
            });
            var tick = sessions.owner.getClass().getDeclaredMethod("tick", ServerPlayer.class);
            tick.setAccessible(true);
            tick.invoke(sessions.owner, sessions.player);
            sessions.verifyClosed();
            assertEquals(1, menu.removals);
        }
    }

    @Test void fullTeardownRetiresPlayerClickHistoryEvenWhenRemovalFails() throws Exception {
        var sessions = new Sessions();
        sessions.opened(1).removalFailure = new IllegalStateException("failed close");
        var field = sessions.owner.getClass().getDeclaredField("playerClickSnapshots");
        field.setAccessible(true);
        var snapshots = (PlayerMenuClickSnapshots) field.get(sessions.owner);
        var slots = sessions.player.inventoryMenu.slots;
        snapshots.remember(6, slots, ItemStack.EMPTY, 100);
        assertTrue(snapshots.permits(6, 0, slots, ItemStack.EMPTY, ItemStack.EMPTY, slot -> false, 101));
        assertThrows(InvocationTargetException.class, sessions::closeAll);
        assertFalse(snapshots.permits(6, 0, slots, ItemStack.EMPTY, ItemStack.EMPTY, slot -> false, 102));
        sessions.verifyClosed();
    }
}
