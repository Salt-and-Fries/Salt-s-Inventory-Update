package com.salts_inventory_update.server;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import com.salts_inventory_update.internal.desktop.DesktopSortSlots;
import com.salts_inventory_update.network.DesktopPackets;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativeStorageRolesTest {
    @BeforeAll static void bootstrap(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static final class Menu extends AbstractContainerMenu {
        Menu(){super(MenuType.GENERIC_3x3,1);addSlot(new Slot(new SimpleContainer(1),0,8,18));}
        @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
        @Override public boolean stillValid(Player p){return true;}
    }
    private static final class Rollback extends RuntimeException { }
    @Test void onlyDefaultMovesUseOptedInMenusAndOrdinaryMovesRemainGeneric() {
        var menu = new Menu();
        assertFalse(DesktopContainerSessions.usesNativeQuickMove(DesktopPackets.QUICK_TARGET_DEFAULT, menu, 0));
        assertThrows(Rollback.class, () -> DesktopRegistrationScope.run("test-native-move", () -> {
            DesktopMenuBindings.register(MenuType.GENERIC_3x3, m -> m.slots.size(), false, null, null,
                    new DesktopMenuBindings.GesturePolicy() {
                        @Override public boolean useNativeQuickMove(AbstractContainerMenu m) { return true; }
                    });
            assertTrue(DesktopContainerSessions.usesNativeQuickMove(DesktopPackets.QUICK_TARGET_DEFAULT, menu, 0));
            assertFalse(DesktopContainerSessions.usesNativeQuickMove(DesktopPackets.QUICK_TARGET_PLAYER_STORAGE, menu, 0));
            assertFalse(DesktopContainerSessions.usesNativeQuickMove(DesktopPackets.QUICK_TARGET_SESSION, menu, 0));
            throw new Rollback();
        }));
        assertFalse(DesktopContainerSessions.usesNativeQuickMove(DesktopPackets.QUICK_TARGET_DEFAULT, menu, 0));
    }

    @Test void explicitNoStorageSuppressesSortEvenWhenAnAdapterExists() {
        assertThrows(Rollback.class,()->DesktopRegistrationScope.run("test-native-roles",()->{
            DesktopSortSlots.registerStorage(MenuType.GENERIC_3x3,(m,s)->false);
            assertFalse(DesktopSortSlots.isStorage(new Menu()));
            assertFalse(DesktopSortSlots.isSource(new Menu()));
            throw new Rollback();
        }));
    }
    @Test void ghostRuleCellsCannotMakeAnExplicitStorageSortTarget() {
        assertThrows(Rollback.class,()->DesktopRegistrationScope.run("test-native-roles",()->{
            DesktopMenuBindings.register(MenuType.GENERIC_3x3,new DesktopMenuBindings.SlotAccess(){
                @Override public int size(AbstractContainerMenu m){return m.slots.size();}
                @Override public boolean isVirtualSlot(AbstractContainerMenu m,Slot s){return true;}
            },false);
            DesktopSortSlots.registerStorage(MenuType.GENERIC_3x3,(m,s)->true);
            assertFalse(DesktopSortSlots.isStorage(new Menu()));
            throw new Rollback();
        }));
    }
    @Test void realExplicitStorageRemainsSortable() {
        assertThrows(Rollback.class,()->DesktopRegistrationScope.run("test-native-roles",()->{
            DesktopSortSlots.registerStorage(MenuType.GENERIC_3x3,(m,s)->true);
            var m=new Menu();assertTrue(DesktopSortSlots.isStorage(m));assertTrue(DesktopSortSlots.storageSlot(m,m.getSlot(0)));
            throw new Rollback();
        }));
    }
}
