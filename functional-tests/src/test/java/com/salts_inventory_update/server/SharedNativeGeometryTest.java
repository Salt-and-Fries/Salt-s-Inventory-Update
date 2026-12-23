package com.salts_inventory_update.server;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import com.salts_inventory_update.internal.desktop.AutomaticContainerSupport;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SharedNativeGeometryTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final class SharedMenu extends AbstractContainerMenu {
        SharedMenu(int id) { super(MenuType.GENERIC_9x5, id); }
        @Override public boolean stillValid(Player player) { return true; }
        @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
    }

    @Test void capabilityIsNarrowedByInstanceAndRollsBackWithItsProvider() {
        var machine = new SharedMenu(1);
        var tool = new SharedMenu(2);
        assertTrue(AutomaticContainerSupport.candidate(null, tool, true));
        var rollback = new IllegalArgumentException("rollback test registration");
        assertSame(rollback, assertThrows(IllegalArgumentException.class, () ->
                DesktopRegistrationScope.run("shared-geometry-test", () -> {
                    DesktopMenuBindings.register(machine.getType(), new DesktopMenuBindings.SlotAccess() {
                        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                        @Override public boolean allowsNativeGeometry(AbstractContainerMenu menu) { return menu == machine; }
                    }, false);
                    assertTrue(AutomaticContainerSupport.candidate(null, machine, true));
                    assertFalse(AutomaticContainerSupport.candidate(null, tool, true));
                    assertFalse(AutomaticContainerSupport.candidate(null, machine, false));
                    assertFalse(AutomaticContainerSupport.candidate(null, tool, false));
                    throw rollback;
                })));
        assertTrue(AutomaticContainerSupport.candidate(null, tool, true));
    }
}
