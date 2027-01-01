package com.salts_inventory_update.client;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContextualIngredientCountsTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static Slot stock(ItemStack stack) {
        return new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public ItemStack getItem() { return stack; }
        };
    }

    @Test void totalsStayPositiveAcrossOversizedStacksAndAlternativeItems() {
        var slots = List.of(stock(new ItemStack(Items.DIRT, Integer.MAX_VALUE - 1)),
            stock(new ItemStack(Items.DIRT, 7)), stock(new ItemStack(Items.SAND, 8)));
        var counts = InventoryDesktopScreen.contextualCounts(slots, new StackedContents());
        assertEquals((long) Integer.MAX_VALUE + 6, counts.get(Items.DIRT).longValue());
        var alternatives = List.of(new ItemStack(Items.DIRT), new ItemStack(Items.SAND));
        assertEquals(Integer.MAX_VALUE, InventoryDesktopScreen.contextualIngredient(alternatives, counts).available());
    }

    @Test void repeatedAlternativesCountOnceAndNamedItemsStayProtected() {
        var named = new ItemStack(Items.DIRT, 20);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Keepsake"));
        var slots = List.of(stock(named), stock(new ItemStack(Items.DIRT, 2)), stock(new ItemStack(Items.SAND, 3)));
        var counts = InventoryDesktopScreen.contextualCounts(slots, new StackedContents());
        var alternatives = List.of(new ItemStack(Items.DIRT), named, new ItemStack(Items.SAND));
        assertEquals(5, InventoryDesktopScreen.contextualIngredient(alternatives, counts).available());
        assertEquals(0, InventoryDesktopScreen.contextualIngredient(List.of(), counts).available());
    }
}
