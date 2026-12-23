package com.salts_inventory_update.internal.desktop;

import static org.junit.jupiter.api.Assertions.*;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.item.Items;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

final class VirtualRecipeSourceContractTest {
    @BeforeAll static void bootstrap(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static final class Menu extends AbstractContainerMenu {
        private Menu(MenuType<?> type){super(type,1);addSlot(new Slot(new SimpleContainer(1),0,0,0));}
        @Override public boolean stillValid(Player player){return true;}
        @Override public ItemStack quickMoveStack(Player player,int slot){return ItemStack.EMPTY;}
    }
    @Test void phantomAuthorityIsDeclaredByItsOwnerWithoutChangingNativeSlotClickability(){
        MenuType<Menu> type=new MenuType<>((id,inventory)->null,FeatureFlags.DEFAULT_FLAGS);
        Menu menu=new Menu(type);Slot phantom=menu.getSlot(0);
        DesktopMenuBindings.register(type,new DesktopMenuBindings.SlotAccess(){
            @Override public int size(AbstractContainerMenu candidate){return candidate.slots.size();}
            @Override public boolean isVirtualSlot(AbstractContainerMenu candidate,Slot slot){return slot==phantom;}
        },false);
        assertTrue(DesktopMenuBindings.isVirtualSlot(menu,phantom));
        assertSame(phantom,DesktopMenuBindings.slot(menu,0),"The native owner still receives its configuration clicks");
    }
    @Test void mirrorOnlyAuthoritativeVirtualValuesFromTheBoundMenu() {
        MenuType<Menu> type = new MenuType<>((id, inventory) -> null, FeatureFlags.DEFAULT_FLAGS);
        var owner = new Menu(type);
        var other = new Menu(type);
        var phantom = owner.getSlot(0);
        DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) { return slot == phantom; }
        }, false);

        var calls = new AtomicInteger();
        var sample = new ItemStack(Items.DIAMOND);
        var registration = DesktopMenuFactories.synchronizeVirtualSlots(Menu.class, (menu, slot, value) -> {
            assertSame(owner, menu);
            assertSame(phantom, slot);
            calls.incrementAndGet();
            slot.container.setItem(slot.getContainerSlot(), value);
        });
        try (registration) {
            DesktopResultSnapshots.full(other, List.of(sample));
            DesktopResultSnapshots.delta(owner, -1, sample);
            DesktopResultSnapshots.delta(owner, 1, sample);
            assertEquals(0, calls.get());
            DesktopResultSnapshots.full(owner, List.of(sample));
            assertEquals(1, calls.get());
            assertNotSame(sample, phantom.getItem());
            assertTrue(ItemStack.matches(sample, phantom.getItem()));
            DesktopResultSnapshots.delta(owner, 0, sample.copy());
            assertEquals(1, calls.get(), "No duplicate writes after native acceptance");
            DesktopResultSnapshots.delta(owner, 0, ItemStack.EMPTY);
            assertTrue(phantom.getItem().isEmpty());
            assertEquals(2, calls.get());
        }
        DesktopResultSnapshots.delta(owner, 0, sample);
        assertEquals(2, calls.get());
        assertTrue(phantom.getItem().isEmpty());
        assertThrows(IllegalArgumentException.class, () ->
            DesktopMenuFactories.synchronizeVirtualSlots(InventoryMenu.class, (menu, slot, value) -> fail()));
    }

    @Test void ordinaryUnregisteredSlotsRemainReal(){
        MenuType<Menu> type=new MenuType<>((id,inventory)->null,FeatureFlags.DEFAULT_FLAGS);
        Menu menu=new Menu(type);
        assertFalse(DesktopMenuBindings.isVirtualSlot(menu,menu.getSlot(0)));
    }
}
