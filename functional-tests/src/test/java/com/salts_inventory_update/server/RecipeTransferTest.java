package com.salts_inventory_update.server;

import java.util.List;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.protocol.DesktopProtocol;

import static org.junit.jupiter.api.Assertions.*;

final class RecipeTransferTest {
    @BeforeAll
    static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    private static ItemStack dirt(int count) {
        return new ItemStack(Items.DIRT, count);
    }

    private static Slot slot(ItemStack stack) {
        Slot slot = new Slot(new SimpleContainer(1), 0, 0, 0);
        slot.set(stack);
        return slot;
    }

    private static RecipeTransfer.Simulation maximum(Slot source, Slot target, int units) {
        var input = new RecipeTransfer.Requirement(target, List.of(dirt(units)));
        return RecipeTransfer.simulate(null, List.of(target), List.of(input), List.of(source),
            true, DesktopProtocol.MAX_TRANSFER_CRAFTS);
    }

    @Test
    void maximumUsesExistingUnitsAndWholeCraftsWithoutMutatingDuringSimulation() {
        Slot source = slot(dirt(10));
        Slot target = slot(dirt(1));
        var plan = maximum(source, target, 3);
        assertNotNull(plan);
        assertEquals(1, target.getItem().getCount());
        assertEquals(10, source.getItem().getCount());
        assertTrue(plan.commit());
        assertEquals(9, target.getItem().getCount());
        assertEquals(2, source.getItem().getCount());
        assertFalse(plan.commit());
    }

    @Test
    void staleSourceCancelsBeforeAnySlotWrite() {
        Slot source = slot(dirt(5));
        Slot target = slot(ItemStack.EMPTY);
        var plan = maximum(source, target, 1);
        assertNotNull(plan);
        source.getItem().shrink(1);
        assertFalse(plan.commit());
        assertEquals(4, source.getItem().getCount());
        assertTrue(target.getItem().isEmpty());
    }

    @Test
    void countSensitiveSlotsMustAcceptFinalStack() {
        Slot source = slot(dirt(8));
        Slot target = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getCount() <= 2; }
        };
        assertNull(maximum(source, target, 1));
        assertEquals(8, source.getItem().getCount());
        assertTrue(target.getItem().isEmpty());
    }

    @Test
    void emptyAlternativesAndUnapprovedOrOverlappingTargetsAreRejected() {
        Slot source = slot(dirt(2));
        Slot grid = slot(ItemStack.EMPTY);
        var missing = new RecipeTransfer.Requirement(grid, List.of());
        var outside = new RecipeTransfer.Requirement(source, List.of(dirt(1)));
        assertNull(RecipeTransfer.simulate(null, List.of(grid), List.of(missing), List.of(source), false, 1));
        assertNull(RecipeTransfer.simulate(null, List.of(grid), List.of(outside), List.of(source), false, 1));
        assertNull(maximum(source, source, 1));
    }

    @Test
    void compatibleExistingGridNeedsNoSupply() {
        Slot grid = slot(dirt(4));
        var input = new RecipeTransfer.Requirement(grid, List.of(dirt(2)));
        var plan = RecipeTransfer.simulate(null, List.of(grid), List.of(input), List.of(), false, 1);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertEquals(4, grid.getItem().getCount());
    }

    @Test
    void gridReplacementReturnsOldIngredientsAndPreservesTotalCounts() {
        Slot grid = slot(new ItemStack(Items.SAND, 3));
        Slot sand = slot(new ItemStack(Items.SAND, 5));
        Slot source = slot(dirt(4));
        var input = new RecipeTransfer.Requirement(grid, List.of(dirt(2)));
        var plan = RecipeTransfer.simulate(null, List.of(grid), List.of(input), List.of(source, sand), false, 1);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertEquals(8, sand.getItem().getCount());
        assertSame(Items.DIRT, grid.getItem().getItem());
        assertEquals(2, grid.getItem().getCount());
        assertEquals(2, source.getItem().getCount());
    }

    @Test
    void callbackThrowingAfterWriteRestoresAllSlotsAndPropagatesFailure() {
        Slot source = slot(dirt(7));
        var failure = new IllegalStateException("failed after write");
        Slot target = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public void setChanged() {
                if (hasItem()) throw failure;
            }
        };
        var plan = maximum(source, target, 1);
        assertNotNull(plan);
        assertSame(failure, assertThrows(IllegalStateException.class, plan::commit));
        assertTrue(target.getItem().isEmpty());
        assertEquals(7, source.getItem().getCount());
    }

    @Test
    void failedRollbackDoesNotDuplicateAStackRetainedByTheTarget() {
        Slot source = slot(dirt(7));
        var failure = new IllegalStateException("read-only after deposit");
        Slot target = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public void setChanged() {
                if (!hasItem()) container.setItem(0, dirt(2));
                throw failure;
            }
        };
        var plan = maximum(source, target, 1);
        assertNotNull(plan);
        assertSame(failure, assertThrows(IllegalStateException.class, plan::commit));
        assertEquals(2, target.getItem().getCount());
        assertEquals(5, source.getItem().getCount());
        assertTrue(failure.getSuppressed().length > 0);
    }

    @Test
    void callbackRewritingAnEarlierSlotCannotCommit() {
        Slot source = slot(dirt(7));
        Slot target = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public void setChanged() {
                if (hasItem()) source.set(dirt(3));
            }
        };
        var plan = maximum(source, target, 1);
        assertNotNull(plan);
        assertThrows(IllegalStateException.class, plan::commit);
        assertTrue(target.getItem().isEmpty());
        assertEquals(7, source.getItem().getCount());
    }
}
