package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemVariants;
import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ItemVariantsTest {
    @BeforeAll static void initialize() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
        DesktopItemVariants.register(List.of(List.of(Items.STONE, Items.GRANITE, Items.DIORITE)),
                new DesktopItemVariants() {
                    @Override public boolean modifierHeld() { return true; }
                    @Override public boolean allows(Slot slot) { return slot.index != 3; }
                });
    }

    private static final class Menu extends AbstractContainerMenu {
        Menu() {
            super(HeadlessFixtures.menuType(), 1);
            var inventory = new SimpleContainer(4);
            addSlot(new Slot(inventory, 0, 0, 0));
            addSlot(new Slot(inventory, 1, 18, 0) {
                @Override public boolean isActive() { return false; }
            });
            addSlot(new Slot(inventory, 2, 36, 0) {
                @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.STONE); }
            });
            addSlot(new Slot(inventory, 3, 54, 0));
            slots.forEach(slot -> slot.set(new ItemStack(Items.STONE, 7)));
        }

        @Override public boolean stillValid(Player player) { return true; }
        @Override public ItemStack quickMoveStack(Player player, int id) { return ItemStack.EMPTY; }
    }

    private static boolean apply(ServerPlayer player, AbstractContainerMenu menu, byte[] data) {
        return ItemVariants.apply(player, menu, data, slot -> true, (stack, item) -> new ItemStack(item, stack.getCount()));
    }

    @Test void requiresAnActiveRealWritableSlotAndAnEmptyCursor() throws Exception {
        var player = HeadlessFixtures.playerWithInventory();
        var menu = new Menu();
        var other = new Menu();
        var request = ItemVariants.request(0, false);
        for (int id : new int[]{-1, 1, 2, 3, 4, Integer.MAX_VALUE})
            assertFalse(apply(player, menu, ItemVariants.request(id, true)));
        assertFalse(apply(player, menu, new byte[0]));
        assertFalse(apply(player, menu, new byte[]{0, 0, 0, 0, 2}));
        assertFalse(ItemVariants.apply(player, menu, request, slot -> false, (s, item) -> fail("fake slot converted")));
        player.inventoryMenu.setCarried(new ItemStack(Items.DIRT));
        assertFalse(apply(player, menu, request));
        player.inventoryMenu.setCarried(ItemStack.EMPTY);
        assertTrue(apply(player, menu, request));
        assertTrue(menu.getSlot(0).getItem().is(Items.DIORITE));
        assertEquals(7, menu.getSlot(0).getItem().getCount());
        assertTrue(apply(player, menu, ItemVariants.request(0, true)));
        for (var m : List.of(menu, other)) for (var slot : m.slots)
            assertTrue(ItemStack.matches(new ItemStack(Items.STONE, 7), slot.getItem()));
    }

    @Test void cannotTransformAnItemLeasedToAnotherWindow() throws Exception {
        var player = HeadlessFixtures.playerWithInventory();
        player.getInventory().setItem(1, new ItemStack(Items.STONE));
        var owner = new Menu();
        DesktopItemSources.register(owner.getType(), (p, menu) ->
                new DesktopItemSources.Source(1, "source", p.getInventory().getItem(1)));
        var request = ItemVariants.request(37, true);
        try (var lease = DesktopItemSourceLocks.acquire(player, owner)) {
            assertNotNull(lease);
            assertFalse(apply(player, player.inventoryMenu, request));
            assertTrue(player.getInventory().getItem(1).is(Items.STONE));
        }
        assertTrue(apply(player, player.inventoryMenu, request));
        assertTrue(player.getInventory().getItem(1).is(Items.GRANITE));
    }

    @Test void invalidRegistrationCannotPublishAPartialFamily() {
        var policy = new DesktopItemVariants() {
            @Override public boolean modifierHeld() { return true; }
            @Override public boolean allows(Slot slot) { return true; }
        };
        assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("variants", () -> {
            DesktopItemVariants.register(List.of(List.of(Items.OAK_PLANKS, Items.SPRUCE_PLANKS)), policy);
            DesktopItemVariants.register(List.of(List.of(Items.OAK_PLANKS, Items.BIRCH_PLANKS)), policy);
        }));
        assertFalse(ItemVariants.scrolling(new ItemStack(Items.OAK_PLANKS), 1.0));
        assertFalse(ItemVariants.scrolling(new ItemStack(Items.STONE), 0));
        assertTrue(ItemVariants.scrolling(new ItemStack(Items.STONE), -1));
    }
}
