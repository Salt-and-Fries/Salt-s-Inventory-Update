package com.salts_inventory_update.server;

import com.mojang.authlib.GameProfile;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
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
            var menu = new ExternalMenu(type, id);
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
}
