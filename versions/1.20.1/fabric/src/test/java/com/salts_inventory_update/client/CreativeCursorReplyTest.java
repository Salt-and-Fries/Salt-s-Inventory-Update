package com.salts_inventory_update.client;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class CreativeCursorReplyTest {
    @BeforeAll static void initialize() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    @Test void followsTheRevisedPlayerMenuOnlyForTheExactCursorAndDestination() throws Exception {
        var menu = HeadlessFixtures.playerWithInventory().inventoryMenu;
        var stack = new ItemStack(Items.STONE);
        var waiting = new CreativeCursorReply(menu, stack.copy(), 0L);
        assertFalse(waiting.remember(-1, stack));
        assertFalse(waiting.remember(menu.slots.size(), stack));
        assertFalse(waiting.remember(36, ItemStack.EMPTY));
        assertTrue(waiting.remember(36, stack));
        menu.incrementStateId();
        assertTrue(waiting.accepts(menu, stack.copy(), 1L));
        assertFalse(waiting.accepts(menu, new ItemStack(Items.DIRT), 1L));
        assertFalse(waiting.accepts(menu, new ItemStack(Items.STONE, 2), 1L));
        assertFalse(waiting.accepts(HeadlessFixtures.playerWithInventory().inventoryMenu, stack, 1L));
        assertFalse(waiting.accepts(menu, stack, 10_000_000_000L));
        menu.getSlot(36).set(new ItemStack(Items.DIRT));
        assertTrue(waiting.remember(36, stack));
        assertFalse(waiting.accepts(menu, stack, 1L));
    }

    @Test void validatesEveryTouchedSlotIncludingInPlaceChanges() throws Exception {
        var menu = HeadlessFixtures.playerWithInventory().inventoryMenu;
        var stack = new ItemStack(Items.STONE);
        menu.getSlot(37).set(stack.copy());
        var waiting = new CreativeCursorReply(menu, stack.copy(), 0L);
        assertTrue(waiting.remember(36, stack));
        assertTrue(waiting.remember(37, stack));
        assertTrue(waiting.accepts(menu, stack, 1L));
        menu.getSlot(37).getItem().grow(1);
        assertFalse(waiting.accepts(menu, stack, 2L));
    }
}
