package com.salts_inventory_update.server;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.internal.desktop.PhysicalSlotKey;
import com.salts_inventory_update.internal.desktop.RecipeSourcePool;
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
    void multipleBulkStoresCanExceedThePlannerCounterWithoutLosingStock() {
        Slot bulk = new Slot(new SimpleContainer(1), 0, 0, 0) {
            private ItemStack stock = dirt(Integer.MAX_VALUE);
            @Override public ItemStack getItem() { return stock; }
            @Override public void set(ItemStack stack) { stock = stack; }
        };
        Slot small = slot(dirt(1));
        Slot target = slot(ItemStack.EMPTY);
        var input = new RecipeTransfer.Requirement(target, List.of(dirt(1)));
        var plan = RecipeTransfer.simulate(null, List.of(target), List.of(input), List.of(bulk, small), true, 64);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertEquals(64, target.getItem().getCount());
        assertEquals(Integer.MAX_VALUE - 64, bulk.getItem().getCount());
        assertEquals(1, small.getItem().getCount());
    }

    @Test
    void staleSourceCancelsBeforeAnySlotWrite() {
        Slot source = slot(dirt(5));
        Slot target = slot(ItemStack.EMPTY);
        var plan = maximum(source, target, 1);
        assertNotNull(plan);
        source.getItem().shrink(1);
        assertFalse(plan.commit());
        assertFalse(plan.committed());
        plan.restore();
        assertEquals(4, source.getItem().getCount());
        assertTrue(target.getItem().isEmpty());
    }

    @Test
    void rejectedContextualResultRestoresOnceAndNeverReplaysTheSnapshot() {
        Slot source = slot(dirt(5));
        Slot target = slot(ItemStack.EMPTY);
        var plan = maximum(source, target, 1);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertTrue(plan.committed());
        plan.restore();
        assertFalse(plan.committed());
        assertEquals(5, source.getItem().getCount());
        assertTrue(target.getItem().isEmpty());
        source.getItem().shrink(1);
        plan.restore();
        assertEquals(4, source.getItem().getCount());
    }

    @Test
    void declinedResultOnlyReturnsWhatTheGridReleased() {
        Slot source = slot(dirt(7));
        Slot target = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public void setChanged() {
                if (!hasItem()) container.setItem(0, dirt(2));
            }
        };
        var plan = maximum(source, target, 1);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertThrows(IllegalStateException.class, plan::restore);
        assertEquals(2, target.getItem().getCount());
        assertEquals(5, source.getItem().getCount());
        assertFalse(plan.committed());
    }

    @Test
    void replacingGridUsesFreePlayerStorageWithoutCountingItAsAnIngredient() throws Exception {
        var player = HeadlessFixtures.playerWithInventory();
        var inventory = player.inventoryMenu;
        Slot source = inventory.getSlot(9);
        Slot excluded = inventory.getSlot(10);
        Slot free = inventory.getSlot(11);
        source.set(dirt(4));
        var protectedKeys = Set.of(PhysicalSlotKey.of(inventory, excluded));
        var preview = new RecipeSourcePool(player, protectedKeys);
        preview.collect(inventory);
        assertEquals(List.of(source), preview.slots());

        var transfer = new RecipeSourcePool(player, protectedKeys);
        transfer.collectPlayerInventoryForTransfer();
        var storage = transfer.slots();
        assertFalse(storage.contains(excluded));
        assertTrue(storage.contains(free));
        assertTrue(storage.stream().allMatch(slot -> slot.container == player.getInventory()
            && slot.getContainerSlot() >= 0 && slot.getContainerSlot() < 36));
        Slot target = slot(new ItemStack(Items.SAND, 3));
        var input = new RecipeTransfer.Requirement(target, List.of(dirt(2)));
        var plan = RecipeTransfer.simulate(player, List.of(target), List.of(input), storage, false, 1);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertSame(Items.SAND, free.getItem().getItem());
        assertEquals(3, free.getItem().getCount());
        assertEquals(2, target.getItem().getCount());
        assertEquals(2, source.getItem().getCount());
    }

    @Test
    void fullBulkFurnaceRejectsTopUpButStillAcceptsFuel() {
        var stored = new ItemStack(Items.OAK_LOG, Integer.MAX_VALUE);
        var input = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public ItemStack getItem() { return stored; }
        };
        var log = slot(new ItemStack(Items.OAK_LOG, 1));
        var fuel = slot(ItemStack.EMPTY);
        assertNull(RecipeTransfer.cook(List.of(log), input, fuel, true, false, stack -> true, stack -> true));
        var refill = RecipeTransfer.cook(List.of(log), input, fuel, false, true, stack -> true, stack -> true);
        assertNotNull(refill);
        assertTrue(refill.commit());
        assertTrue(log.getItem().isEmpty());
        assertEquals(1, fuel.getItem().getCount());
        assertEquals(Integer.MAX_VALUE, input.getItem().getCount());
    }

    @Test
    void cookingUsesAnotherEligibleIngredientToReserveTheOnlyFuel() {
        Slot log = slot(new ItemStack(Items.OAK_LOG, 1));
        Slot other = slot(new ItemStack(Items.SAND, 1));
        Slot input = slot(ItemStack.EMPTY);
        Slot fuel = slot(ItemStack.EMPTY);
        assertNull(RecipeTransfer.cook(List.of(log), input, fuel, true, true, stack -> true, stack -> true));
        var plan = RecipeTransfer.cook(List.of(log, other), input, fuel, true, true,
            stack -> true, stack -> stack.getItem() == Items.OAK_LOG);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertTrue(log.getItem().isEmpty());
        assertTrue(other.getItem().isEmpty());
        assertSame(Items.SAND, input.getItem().getItem());
        assertSame(Items.OAK_LOG, fuel.getItem().getItem());
    }

    @Test
    void cookingConfirmationUsesStagedInputAndRechecksFuelAfterCallbacks() {
        Slot coal = slot(new ItemStack(Items.COAL, 2));
        Slot input = slot(new ItemStack(Items.SAND, 1));
        ItemStack staged = input.getItem();
        Slot fuel = slot(ItemStack.EMPTY);
        var stale = RecipeTransfer.cook(List.of(coal), input, fuel, false, true, stack -> true, stack -> {
            coal.getItem().shrink(1);
            return true;
        });
        assertNotNull(stale);
        assertFalse(stale.commit());
        stale.restore();
        assertTrue(fuel.getItem().isEmpty());
        assertEquals(1, coal.getItem().getCount());
        var plan = RecipeTransfer.cook(List.of(coal), input, fuel, false, true, stack -> true, stack -> true);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertTrue(coal.getItem().isEmpty());
        assertSame(staged, input.getItem());
        assertSame(Items.COAL, fuel.getItem().getItem());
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
    void browserCombinesOpenStorageAndInventoryAndTopsUpOnRepeatedClicks() {
        Slot player = slot(dirt(1));
        Slot chest = slot(dirt(7));
        var sources = stored(player, chest);
        List<Slot> grid = List.of(slot(ItemStack.EMPTY), slot(ItemStack.EMPTY));
        var inputs = grid.stream().map(target -> new RecipeTransfer.Requirement(target, List.of(dirt(1)))).toList();
        for (int batches : List.of(1, 2, 4)) {
            var plan = RecipeTransfer.crafting(null, grid, inputs, sources, batches == 4, batches != 1);
            assertNotNull(plan);
            assertTrue(plan.commit());
            assertTrue(player.getItem().isEmpty());
            assertEquals(8 - 2 * batches, chest.getItem().getCount());
            for (Slot target : grid) assertEquals(batches, target.getItem().getCount());
        }
    }

    @Test
    void browserCanRedistributeAPartialGridWithoutTemporaryStorage() {
        List<Slot> grid = List.of(slot(dirt(2)), slot(ItemStack.EMPTY));
        var inputs = grid.stream().map(target -> new RecipeTransfer.Requirement(target, List.of(dirt(1)))).toList();
        var plan = RecipeTransfer.crafting(null, grid, inputs, stored(), false, false);
        assertNotNull(plan);
        assertTrue(plan.commit());
        for (Slot target : grid) assertEquals(1, target.getItem().getCount());
    }

    @Test
    void gridSwapCanUseStorageFreedByTheSameTransferAndRejectsInsufficientSpace() {
        Slot grid = slot(new ItemStack(Items.SAND, 1));
        Slot storage = slot(dirt(2));
        var input = new RecipeTransfer.Requirement(grid, List.of(dirt(1)));
        assertNull(RecipeTransfer.crafting(null, List.of(grid), List.of(input), stored(storage), false, false));
        assertEquals(2, storage.getItem().getCount());
        assertSame(Items.SAND, grid.getItem().getItem());
        var plan = RecipeTransfer.crafting(null, List.of(grid), List.of(input), stored(storage), true, false);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertSame(Items.DIRT, grid.getItem().getItem());
        assertEquals(2, grid.getItem().getCount());
        assertSame(Items.SAND, storage.getItem().getItem());
    }

    private static RecipeTransfer.Sources stored(Slot... slots) {
        return new RecipeTransfer.Sources(List.of(slots), List.of(slots));
    }

    @Test
    void browserRebalancesACompleteGridWhenItCanStageMoreBatches() {
        for (boolean maximum : List.of(false, true)) {
            List<Slot> grid = List.of(slot(dirt(5)), slot(dirt(1)), slot(dirt(1)), slot(dirt(1)));
            var inputs = grid.stream().map(target -> new RecipeTransfer.Requirement(target, List.of(dirt(1)))).toList();
            var plan = RecipeTransfer.crafting(null, grid, inputs, stored(), maximum, true);
            assertNotNull(plan);
            assertTrue(plan.commit());
            for (Slot target : grid) assertEquals(2, target.getItem().getCount());
        }
    }

    @Test
    void browserFreesASmallerStackForDisplacedItemsWhenInventoryIsFull() {
        Slot large = slot(dirt(2));
        Slot small = slot(dirt(1));
        Slot target = slot(new ItemStack(Items.SAND, 1));
        var input = new RecipeTransfer.Requirement(target, List.of(dirt(1)));
        var plan = RecipeTransfer.crafting(null, List.of(target), List.of(input), stored(large, small), false, false);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertEquals(2, large.getItem().getCount());
        assertSame(Items.SAND, small.getItem().getItem());
        assertSame(Items.DIRT, target.getItem().getItem());
        assertEquals(1, target.getItem().getCount());
    }

    @Test
    void browserReturnsDisplacedItemsToFreeOpenStorageWhenPlayerInventoryIsFull() throws Exception {
        var player = HeadlessFixtures.playerWithInventory();
        for (int index = 9; index < 45; index++)
            player.inventoryMenu.getSlot(index).set(new ItemStack(Items.COAL, 64));
        var type = HeadlessFixtures.menuType();
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> true);
        var chest = new AbstractContainerMenu(type, 1) {
            final SimpleContainer contents = new SimpleContainer(2);
            final Slot source = addSlot(new Slot(contents, 0, 0, 0));
            final Slot free = addSlot(new Slot(contents, 1, 18, 0));
            @Override public boolean stillValid(Player owner) { return true; }
            @Override public ItemStack quickMoveStack(Player owner, int index) { return ItemStack.EMPTY; }
        };
        chest.source.set(new ItemStack(Items.SAND, 2));
        var preview = new RecipeSourcePool(player, Set.of());
        preview.collect(chest);
        assertEquals(List.of(chest.source), preview.slots());

        var pool = new RecipeSourcePool(player, Set.of());
        var storage = new LinkedHashMap<Slot, AbstractContainerMenu>();
        pool.collectForTransfer(player.inventoryMenu, storage);
        pool.collectForTransfer(chest, storage);
        assertSame(chest, storage.get(chest.free));
        var sources = new RecipeTransfer.Sources(pool.slots(), storage.keySet());
        Slot target = slot(dirt(1));
        var input = new RecipeTransfer.Requirement(target, List.of(new ItemStack(Items.SAND, 1)));
        var plan = RecipeTransfer.crafting(player, List.of(target), List.of(input), sources, false, false);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertSame(Items.DIRT, chest.free.getItem().getItem());
        assertEquals(1, chest.free.getItem().getCount());
        assertSame(Items.SAND, chest.source.getItem().getItem());
        assertEquals(1, chest.source.getItem().getCount());
        assertSame(Items.SAND, target.getItem().getItem());
        assertEquals(1, target.getItem().getCount());
    }

    @Test
    void browserCanTakeFromMachineInputsButCannotReturnDisplacedItemsToThem() throws Exception {
        var player = HeadlessFixtures.playerWithInventory();
        var machine = new AbstractContainerMenu(HeadlessFixtures.menuType(), 1) {
            final Slot fuel = addSlot(new Slot(new SimpleContainer(1), 0, 0, 0));
            final Slot emptyInput = addSlot(new Slot(new SimpleContainer(1), 0, 18, 0));
            @Override public boolean stillValid(Player owner) { return true; }
            @Override public ItemStack quickMoveStack(Player owner, int index) { return ItemStack.EMPTY; }
        };
        machine.fuel.set(new ItemStack(Items.COAL, 1));
        var pool = new RecipeSourcePool(player, Set.of());
        var storage = new LinkedHashMap<Slot, AbstractContainerMenu>();
        pool.collectForTransfer(machine, storage);
        assertEquals(List.of(machine.fuel), pool.slots());
        assertTrue(storage.isEmpty());
        Slot target = slot(new ItemStack(Items.OAK_PLANKS, 1));
        var input = new RecipeTransfer.Requirement(target, List.of(new ItemStack(Items.COAL, 1)));
        var full = new RecipeTransfer.Sources(pool.slots(), storage.keySet());
        assertNull(RecipeTransfer.crafting(player, List.of(target), List.of(input), full, false, false));
        assertTrue(machine.emptyInput.getItem().isEmpty());
        assertSame(Items.COAL, machine.fuel.getItem().getItem());
        assertSame(Items.OAK_PLANKS, target.getItem().getItem());

        pool.collectForTransfer(player.inventoryMenu, storage);
        var free = new RecipeTransfer.Sources(pool.slots(), storage.keySet());
        var plan = RecipeTransfer.crafting(player, List.of(target), List.of(input), free, false, false);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertTrue(machine.fuel.getItem().isEmpty());
        assertTrue(machine.emptyInput.getItem().isEmpty());
        assertSame(Items.COAL, target.getItem().getItem());
        var first = storage.entrySet().iterator().next();
        assertSame(player.inventoryMenu, first.getValue());
        assertSame(Items.OAK_PLANKS, first.getKey().getItem().getItem());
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
    void returnedIngredientsRespectTheFinalStackLimitOfStorageSlots() {
        Slot target = slot(new ItemStack(Items.SAND, 2));
        Slot restricted = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getCount() <= 2; }
        };
        restricted.set(new ItemStack(Items.SAND, 1));
        Slot source = slot(dirt(4));
        Slot free = slot(ItemStack.EMPTY);
        var input = new RecipeTransfer.Requirement(target, List.of(dirt(1)));
        var plan = RecipeTransfer.simulate(null, List.of(target), List.of(input),
            List.of(source, restricted, free), false, 1);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertEquals(1, restricted.getItem().getCount());
        assertSame(Items.SAND, free.getItem().getItem());
        assertEquals(2, free.getItem().getCount());
        assertEquals(1, target.getItem().getCount());
        assertEquals(3, source.getItem().getCount());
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
