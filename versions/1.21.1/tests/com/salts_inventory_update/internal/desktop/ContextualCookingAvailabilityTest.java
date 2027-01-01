package com.salts_inventory_update.internal.desktop;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ContextualCookingAvailabilityTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion(); Bootstrap.bootStrap();
    }
    @Test void bulkSourceUsesTheProposedCellCountForInputAndFuel() {
        var logs = new ItemStack(Items.OAK_LOG, 128);
        var input = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getCount() == 3; }
        };
        var fuel = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getCount() == 1; }
        };
        var result = ContextualCookingAvailability.allocate(List.of(logs),
            stack -> ContextualCookingAvailability.acceptsOne(input, stack, 2),
            stack -> ContextualCookingAvailability.acceptsOne(fuel, stack, 0), true);
        assertTrue(result.ready());
        assertEquals(127, result.fuelAvailable());
        assertEquals(128, logs.getCount());
        assertFalse(ContextualCookingAvailability.acceptsOne(fuel, logs, 1));
    }

    @Test void fullOrOversizedInputsCannotWrapIntoAnEmptyProposal() {
        var input = new Slot(new SimpleContainer(1), 0, 0, 0);
        var ore = new ItemStack(Items.IRON_ORE, 128);
        assertTrue(ContextualCookingAvailability.acceptsOne(input, ore, 63));
        assertFalse(ContextualCookingAvailability.acceptsOne(input, ore, 64));
        assertFalse(ContextualCookingAvailability.acceptsOne(input, ore, Integer.MAX_VALUE));
    }

    @Test void oneLogCannotSupplyBothCharcoalInputAndFuel() {
        ItemStack log = new ItemStack(Items.OAK_LOG);
        var result = ContextualCookingAvailability.allocate(List.of(log), stack -> stack.is(Items.OAK_LOG), stack -> stack.is(Items.OAK_LOG), true);
        assertFalse(result.ready());
        assertEquals(0, result.fuelAvailable(), "Fuel Have must exclude the one reserved ingredient");
        assertEquals(1, log.getCount(), "Availability checks cannot consume the input");
    }
    @Test void twoLogsSupplyDistinctInputAndFuelUnitsWithoutChangingTheSource() {
        ItemStack logs = new ItemStack(Items.OAK_LOG, 2);
        var result = ContextualCookingAvailability.allocate(List.of(logs), stack -> stack.is(Items.OAK_LOG), stack -> stack.is(Items.OAK_LOG), true);
        assertTrue(result.ready());
        assertEquals(0, result.inputIndex()); assertEquals(0, result.fuelIndex());
        assertEquals(1, result.fuelAvailable());
        assertEquals(2, logs.getCount());
    }
    @Test void separateFuelIsAvailableAfterReservingOneLog() {
        ItemStack log = new ItemStack(Items.OAK_LOG), coal = new ItemStack(Items.COAL);
        var result = ContextualCookingAvailability.allocate(List.of(log, coal), stack -> stack.is(Items.OAK_LOG),
            stack -> stack.is(Items.OAK_LOG) || stack.is(Items.COAL), true);
        assertTrue(result.ready());
        assertEquals(0, result.inputIndex()); assertEquals(1, result.fuelIndex());
        assertEquals(1, result.fuelAvailable());
        assertEquals(1, log.getCount()); assertEquals(1, coal.getCount());
    }
    @Test void allocationCanChooseAnotherInputVariantToPreserveTheOnlyFuel() {
        ItemStack fuelInput = new ItemStack(Items.OAK_LOG), otherInput = new ItemStack(Items.STRIPPED_OAK_LOG);
        var result = ContextualCookingAvailability.allocate(List.of(fuelInput, otherInput),
            stack -> stack.is(Items.OAK_LOG) || stack.is(Items.STRIPPED_OAK_LOG), stack -> stack.is(Items.OAK_LOG), true);
        assertTrue(result.ready());
        assertEquals(1, result.inputIndex()); assertEquals(0, result.fuelIndex());
        assertEquals(1, result.fuelAvailable());
    }
    @Test void AlreadyBurningFurnaceNeedsOnlyOneAvailableIngredient() {
        var result = ContextualCookingAvailability.allocate(List.of(new ItemStack(Items.OAK_LOG)),
            stack -> stack.is(Items.OAK_LOG), stack -> stack.is(Items.OAK_LOG), false);
        assertTrue(result.ready());
        assertEquals(-1, result.fuelIndex());
        assertEquals(0, result.fuelAvailable());
    }
}
