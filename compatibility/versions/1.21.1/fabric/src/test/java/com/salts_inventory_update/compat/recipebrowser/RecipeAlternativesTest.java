package com.salts_inventory_update.compat.recipebrowser;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class RecipeAlternativesTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void onlyStockedVariantCanAppearPastTheFirst128Choices() {
        var card = new RecipeAlternatives();
        var generation = new Object();
        var options = card.get(generation, 0, entries -> {
            for (int i = 1; i <= 256; i++) {
                var stack = new ItemStack(Items.OAK_PLANKS);
                stack.set(DataComponents.REPAIR_COST, i);
                entries.add(stack, 1);
                entries.add(stack.copy(), 1);
            }
        });
        assertEquals(256, options.size());
        var owned = new ItemStack(Items.OAK_PLANKS);
        owned.set(DataComponents.REPAIR_COST, 129);
        assertTrue(RecipeBrowserTransferPlan.canSupplyInputs(List.of(owned), List.of(options)));
        assertSame(options, card.get(generation, 0, entries -> fail("rebuilt input during paint")));
    }

    @Test void countsRemainDistinctAndReloadDiscardsEveryCachedInput() {
        var card = new RecipeAlternatives();
        var generation = new Object();
        var stack = new ItemStack(Items.DIRT);
        var options = card.get(generation, 0, entries -> {
            entries.add(stack, 1);
            entries.add(stack, 2);
            entries.add(stack, Long.MAX_VALUE);
        });
        assertEquals(List.of(1, 2, Integer.MAX_VALUE), options.stream().map(ItemStack::getCount).toList());
        assertEquals(1, stack.getCount());
        assertTrue(card.get(generation, 1, entries -> {}).isEmpty());
        var reloaded = new Object();
        assertTrue(card.get(reloaded, 0, entries -> {}).isEmpty());
        assertEquals(1, card.get(reloaded, 1, entries -> entries.add(stack, 1)).size());
    }
}
