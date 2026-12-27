package com.salts_inventory_update.server;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import com.salts_inventory_update.internal.desktop.DesktopSortSlots;
import com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory;
import com.salts_inventory_update.network.DesktopPackets;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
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

    private static final class PolicyChest extends ChestMenu implements DesktopSortSlots.ChestPolicy {
        private boolean manual;
        PolicyChest() { super(MenuType.GENERIC_9x4, 1, new Inventory(null), new SimpleContainer(36), 4); }
        @Override public void salts_inventory_update$markManualChest() { manual = true; }
        @Override public boolean salts_inventory_update$manualChest() { return manual; }
    }

    @Test void transientRestrictionIsBoundToAnIndividualMenuAndRegistrationRollsBack() {
        var name = net.minecraft.network.chat.Component.literal("Trash Can");
        var provider = new net.minecraft.world.SimpleMenuProvider((id, inventory, p) -> new PolicyChest(), name);
        var other = new net.minecraft.world.SimpleMenuProvider((id, inventory, p) -> new PolicyChest(), name);
        var disposable = new PolicyChest();
        assertThrows(Rollback.class, () -> DesktopRegistrationScope.run("test-manual-provider", () -> {
            DesktopMenuBindings.excludeChestStorage(MenuType.GENERIC_9x4, p -> p == provider);
            DesktopSortSlots.bindServerChest(disposable, provider);
            assertFalse(DesktopSortSlots.isStorage(disposable));
            assertFalse(DesktopSortSlots.sourceSlot(disposable, disposable.getSlot(0)));
            var named = new PolicyChest();
            DesktopSortSlots.bindServerChest(named, other);
            assertTrue(DesktopSortSlots.isStorage(named));
            var threeRows = ChestMenu.threeRows(2, new Inventory(null), new SimpleContainer(27));
            DesktopSortSlots.bindServerChest(threeRows, provider);
            assertTrue(DesktopSortSlots.isStorage(threeRows));
            throw new Rollback();
        }));
        var later = new PolicyChest();
        DesktopSortSlots.bindServerChest(later, provider);
        assertTrue(DesktopSortSlots.isStorage(later));
        assertFalse(DesktopSortSlots.isStorage(disposable));
        assertThrows(IllegalArgumentException.class, () -> DesktopSortSlots.markManualChest(new Menu()));
    }

    @Test void manualBlockBeatsGenericStoragePolicyWithoutChangingOtherChestWindows() {
        var inventory = new Inventory(null);
        var barrel = new BarrelBlockEntity(BlockPos.ZERO, Blocks.BARREL.defaultBlockState()) {
            @Override public void startOpen(Player player) { } // No connected player in this fixture.
        };
        var direct = ChestMenu.threeRows(1, inventory, barrel);
        var unrelated = ChestMenu.threeRows(2, inventory, new SimpleContainer(27));
        assertTrue(DesktopSortSlots.isStorage(direct));
        assertThrows(Rollback.class, () -> DesktopRegistrationScope.run("test-manual-chest", () -> {
            DesktopMenuBindings.registerStorage(MenuType.GENERIC_9x3, (menu, slot) -> true);
            DesktopMenuBindings.excludeChestStorage(Blocks.BARREL);
            assertFalse(DesktopSortSlots.isStorage(direct));
            assertFalse(DesktopSortSlots.isSource(direct));
            assertFalse(DesktopSortSlots.storageSlot(direct, direct.getSlot(0)));
            assertTrue(DesktopSortSlots.isStorage(unrelated));
            assertTrue(DesktopSortSlots.sourceSlot(unrelated, unrelated.getSlot(0)));
            throw new Rollback();
        }));
        assertTrue(DesktopSortSlots.isStorage(direct));
        assertTrue(DesktopSortSlots.storageSlot(direct, direct.getSlot(0)));
    }
    @Test void directedMoveMatchesActualPlayerStorageAcrossMenuLayouts() {
        var player = new Inventory(null);
        var source = ChestMenu.threeRows(1, player);
        var target = ChestMenu.sixRows(2, player);
        var unrelated = ChestMenu.sixRows(3, new Inventory(null));
        assertEquals(54, PhysicalPlayerInventory.physicalSlotIndexInMenu(source, source.getSlot(27), target));
        assertEquals(89, PhysicalPlayerInventory.physicalSlotIndexInMenu(source, source.getSlot(62), target));
        assertEquals(-1, PhysicalPlayerInventory.physicalSlotIndexInMenu(source, source.getSlot(27), unrelated));
        assertEquals(-1, PhysicalPlayerInventory.physicalSlotIndexInMenu(source, source.getSlot(0), target));
    }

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

    @Test void nonPickupFiltersRequireTheMenusOwnDefaultAction() {
        var menu = new Menu();
        var filter = menu.getSlot(0);
        var physical = new Slot(new SimpleContainer(1), 0, 8, 36);
        for (boolean nativeAction : new boolean[]{false, true}) {
            assertThrows(Rollback.class, () -> DesktopRegistrationScope.run("test-virtual-filter", () -> {
                DesktopMenuBindings.register(MenuType.GENERIC_3x3, new DesktopMenuBindings.SlotAccess() {
                    @Override public int size(AbstractContainerMenu m) { return m.slots.size(); }
                    @Override public boolean isVirtualSlot(AbstractContainerMenu m, Slot slot) { return slot == filter; }
                }, false, null, null, new DesktopMenuBindings.GesturePolicy() {
                    @Override public boolean useNativeQuickMove(AbstractContainerMenu m) { return nativeAction; }
                });
                var source = new DesktopPackets.DesktopSlotReference(1, 31L, 0, 0);
                var player = new DesktopPackets.DesktopSessionReference(DesktopPackets.PLAYER_MENU_SESSION, 32L, 0);
                var other = new DesktopPackets.DesktopSessionReference(2, 33L, 0);
                var shift = new DesktopPackets.DesktopClickAction(source, 0, true, DesktopPackets.QUICK_TARGET_DEFAULT, player);
                assertEquals(nativeAction, DesktopContainerSessions.sequenceSourceAllowed(menu, filter, shift, 1));
                assertFalse(DesktopContainerSessions.sequenceSourceAllowed(menu, filter, shift, 2));
                assertTrue(DesktopContainerSessions.sequenceSourceAllowed(menu, physical, shift, 2));
                for (var rejected : java.util.List.of(
                        new DesktopPackets.DesktopClickAction(source, 0, false),
                        new DesktopPackets.DesktopClickAction(source, 0, true),
                        new DesktopPackets.DesktopClickAction(source, 1, true, DesktopPackets.QUICK_TARGET_DEFAULT, player),
                        new DesktopPackets.DesktopClickAction(source, 0, true, DesktopPackets.QUICK_TARGET_DEFAULT, other),
                        new DesktopPackets.DesktopClickAction(source, 0, true, DesktopPackets.QUICK_TARGET_SESSION, other),
                        new DesktopPackets.DesktopClickAction(source, 0, true, DesktopPackets.QUICK_TARGET_PLAYER_STORAGE, player),
                        new DesktopPackets.DesktopClickAction(source, 0, true, DesktopPackets.QUICK_TARGET_PLAYER_EQUIPMENT, player)))
                    assertFalse(DesktopContainerSessions.sequenceSourceAllowed(menu, filter, rejected, 1));
                assertEquals(nativeAction, DesktopContainerSessions.permitsVirtualAction(
                        DesktopPackets.QUICK_TARGET_DEFAULT, menu, filter));
                assertFalse(DesktopContainerSessions.permitsVirtualAction(DesktopPackets.QUICK_TARGET_DEFAULT, menu, physical));
                assertFalse(DesktopContainerSessions.permitsVirtualAction(DesktopPackets.QUICK_TARGET_SESSION, menu, filter));
                assertFalse(DesktopContainerSessions.permitsVirtualAction(DesktopPackets.QUICK_TARGET_PLAYER_STORAGE, menu, filter));
                assertFalse(DesktopContainerSessions.permitsVirtualAction(DesktopPackets.QUICK_TARGET_PLAYER_EQUIPMENT, menu, filter));
                throw new Rollback();
            }));
        }
        assertFalse(DesktopContainerSessions.permitsVirtualAction(DesktopPackets.QUICK_TARGET_DEFAULT, menu, filter));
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
