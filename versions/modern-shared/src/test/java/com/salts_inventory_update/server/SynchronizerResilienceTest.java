package com.salts_inventory_update.server;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.internal.desktop.DesktopSynchronizerOverride;
import com.salts_inventory_update.server.MenuResilienceTest.ExternalMenu;
import com.salts_inventory_update.server.MenuResilienceTest.Sessions;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class SynchronizerResilienceTest {
    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    @Test void failedExternalSynchronizerPreservesPreviousWindowAndAllowsRetry() throws Exception {
        var sessions = new Sessions();
        var openingFailure = new IllegalArgumentException("broken initial synchronization");
        var removalFailure = new IllegalStateException("broken cleanup");
        class TestMenu extends ExternalMenu {
            int attempts;
            TestMenu() { super(sessions.type, 2); }
            @Override public void setSynchronizer(ContainerSynchronizer synchronizer) {
                attempts++;
                assertSame(synchronizer, DesktopSynchronizerOverride.preserveDesktop(null));
                assertTrue(DesktopItemSources.isInventorySlotLocked(sessions.player, 2));
                if (this.removalFailure != null) {
                    setCarried(new ItemStack(Items.DIRT, 7));
                    throw openingFailure;
                }
            }
        }

        var previous = sessions.opened(1);
        Object owner = sessions.registered.get(1);
        var failed = new TestMenu();
        failed.removalFailure = removalFailure;
        Object incoming = HeadlessFixtures.serverSession(2, failed);
        Class<?> sessionType = incoming.getClass();
        var replace = sessions.owner.getClass().getDeclaredMethod("replace", ServerPlayer.class, sessionType, sessionType);
        replace.setAccessible(true);
        var error = assertThrows(InvocationTargetException.class,
            () -> replace.invoke(sessions.owner, sessions.player, owner, incoming));
        assertSame(openingFailure, error.getCause());
        assertArrayEquals(new Throwable[]{removalFailure}, openingFailure.getSuppressed());
        assertEquals(1, failed.attempts);
        assertEquals(1, failed.removals);
        assertEquals(0, previous.removals);
        assertEquals(Map.of(1, owner), sessions.registered);
        assertTrue(DesktopItemSources.isInventorySlotLocked(sessions.player, 1));
        assertFalse(DesktopItemSources.isInventorySlotLocked(sessions.player, 2));
        assertTrue(sessions.player.inventoryMenu.getCarried().isEmpty());
        assertNull(DesktopSynchronizerOverride.preserveDesktop(null));

        var retry = new TestMenu();
        var add = sessions.owner.getClass().getDeclaredMethod("add", ServerPlayer.class, sessionType);
        add.setAccessible(true);
        add.invoke(sessions.owner, sessions.player, HeadlessFixtures.serverSession(2, retry));
        assertEquals(1, retry.attempts);
        assertTrue(DesktopItemSources.isInventorySlotLocked(sessions.player, 2));
        sessions.closeAll();
        sessions.verifyClosed();
        assertEquals(1, previous.removals);
        assertEquals(1, retry.removals);
        assertEquals(1, failed.removals);
    }
}
