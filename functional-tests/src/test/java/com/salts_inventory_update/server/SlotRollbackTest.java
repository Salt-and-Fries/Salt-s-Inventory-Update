package com.salts_inventory_update.server;

import java.util.ArrayList;
import java.util.List;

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

import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;

import static org.junit.jupiter.api.Assertions.*;

final class SlotRollbackTest {
    @BeforeAll
    static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    private final AbstractContainerMenu menu = new AbstractContainerMenu(null, 1) {
        @Override public boolean stillValid(Player player) { return true; }
        @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    };

    private SlotRollback rollback(SlotRollback.Restorer restore) {
        return new SlotRollback(menu, menu::setCarried, restore,
            (a, b) -> ItemStack.matches(a.copyWithCount(1), b.copyWithCount(1)));
    }

    private SlotMutationPlan plan(int before, int count) {
        Slot slot = new Slot(new SimpleContainer(1), 0, 0, 0);
        slot.set(dirt(count));
        return new SlotMutationPlan(menu, slot, dirt(before));
    }

    private static ItemStack dirt(int count) {
        return count == 0 ? ItemStack.EMPTY : new ItemStack(Items.DIRT, count);
    }

    @Test
    void snapshotsAreNotChangedByCallersOrOriginalStacks() {
        ItemStack input = dirt(5);
        SlotMutationPlan plan = new SlotMutationPlan(menu, plan(0, 5).slot(), input);
        input.shrink(1);
        plan.before().shrink(1);
        plan.expected().shrink(1);
        assertTrue(plan.matchesBefore());
        assertTrue(plan.matchesExpected());
        plan.expect(input);
        input.shrink(1);
        assertEquals(-1, plan.countChange());
        assertEquals(5, plan.before().getCount());
        assertEquals(4, plan.expected().getCount());
    }

    @Test
    void dragRemeasuresAfterReverseOrderCallbacks() {
        var first = plan(0, 3);
        var last = plan(1, 4);
        var order = new ArrayList<Slot>();
        rollback((m, slot, snapshot, description) -> {
            order.add(slot);
            slot.set(snapshot);
            if (slot == first.slot()) last.slot().set(dirt(3));
        }).rollbackDrag(List.of(first, last), dirt(6), false);
        assertEquals(List.of(last.slot(), first.slot()), order);
        assertEquals(4, menu.getCarried().getCount());
    }

    @Test
    void repeatedReaderFailureStillRestoresOtherTargetsAndReconcilesCursor() {
        var good = plan(0, 3);
        var failure = new IllegalStateException("slot read failed");
        Slot broken = new Slot(new SimpleContainer(1), 0, 0, 0) {
            @Override public ItemStack getItem() { throw failure; }
        };
        var plans = List.of(good, new SlotMutationPlan(menu, broken, ItemStack.EMPTY));
        menu.setCarried(dirt(6));
        var recovery = rollback((m, slot, snapshot, description) -> slot.set(snapshot));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> recovery.rollbackDrag(plans, dirt(6), false)));
        assertTrue(good.matchesBefore());
        assertTrue(menu.getCarried().isEmpty());
        var clone = rollback((m, slot, snapshot, description) -> slot.set(snapshot));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> clone.rollbackDrag(plans, dirt(6), true)));
        assertEquals(6, menu.getCarried().getCount());
    }

    @Test
    void pickupNeverConvertsAnUnrelatedSourceLossIntoCursorItems() {
        var valid = plan(6, 2);
        var other = new SlotMutationPlan(menu, plan(0, 0).slot(), new ItemStack(Items.SAND, 5));
        var recovery = rollback((m, slot, snapshot, description) -> { throw new IllegalStateException("read-only"); });
        assertThrows(IllegalStateException.class, () -> recovery.rollbackPickupAll(List.of(valid, other), dirt(3)));
        assertEquals(7, menu.getCarried().getCount());
        assertSame(Items.DIRT, menu.getCarried().getItem());
    }

    @Test
    void aliasedPickupSourcesCountOnceAndCannotExceedCapacity() {
        var shared = plan(5, 1);
        var recovery = rollback((m, slot, snapshot, description) -> { throw new IllegalStateException("read-only"); });
        assertThrows(IllegalStateException.class, () -> recovery.rollbackPickupAll(List.of(shared, shared), dirt(4)));
        assertEquals(8, menu.getCarried().getCount());
        var capped = rollback((m, slot, snapshot, description) -> { throw new IllegalStateException("read-only"); });
        assertThrows(IllegalStateException.class, () -> capped.rollbackPickupAll(List.of(shared), dirt(63)));
        assertEquals(64, menu.getCarried().getCount());
    }

    @Test
    void pickupOffsetsLossesWithGainsAcrossDistinctSources() {
        var source = plan(5, 3);
        var other = plan(0, 2);
        var recovery = rollback((m, slot, snapshot, description) -> { throw new IllegalStateException("read-only"); });
        assertThrows(IllegalStateException.class, () -> recovery.rollbackPickupAll(List.of(source, other), dirt(4)));
        assertEquals(4, menu.getCarried().getCount());
    }

    @Test
    void cursorPublicationCanRewriteAPreviouslyRestoredTarget() {
        var target = plan(0, 2);
        var recovery = new SlotRollback(menu, stack -> {
            menu.setCarried(stack);
            target.slot().set(dirt(3));
        }, (m, slot, snapshot, description) -> slot.set(snapshot), (a, b) -> a.getItem() == b.getItem());
        recovery.rollbackDrag(List.of(target), dirt(4), false);
        assertEquals(1, menu.getCarried().getCount());
    }

    @Test
    void quickMoveReconcilesATargetRewrittenByTheSourceCallback() {
        var source = plan(10, 6);
        var target = plan(0, 4);
        var recovery = rollback((m, slot, snapshot, description) -> {
            slot.set(snapshot);
            if (slot == source.slot()) target.slot().set(dirt(2));
        });
        assertThrows(IllegalStateException.class, () ->
            recovery.rollbackQuickMoveTransaction(source, dirt(1), List.of(target)));
        assertEquals(8, source.slot().getItem().getCount());
        assertEquals(2, target.slot().getItem().getCount());
        assertEquals(1, menu.getCarried().getCount());
    }

    @Test
    void quickMoveIncludesCreditsAddedWhilePublishingTheCursor() {
        var source = plan(10, 6);
        var target = plan(0, 4);
        var recovery = new SlotRollback(menu, stack -> {
            menu.setCarried(stack);
            target.slot().set(dirt(2));
        }, (m, slot, snapshot, description) -> slot.set(snapshot), (a, b) -> a.getItem() == b.getItem());
        assertThrows(IllegalStateException.class, () ->
            recovery.rollbackQuickMoveTransaction(source, dirt(1), List.of(target)));
        assertEquals(8, source.slot().getItem().getCount());
        assertEquals(2, target.slot().getItem().getCount());
    }

    @Test
    void detachedMenuCannotReplaceTheCursorDuringPublication() {
        var recovery = new SlotRollback(menu, stack -> menu.setCarried(dirt(18)),
            (m, slot, snapshot, description) -> slot.set(snapshot), (a, b) -> a.getItem() == b.getItem());
        assertThrows(IllegalStateException.class, () -> recovery.rollbackPickupAll(List.of(plan(4, 4)), dirt(3)));
        assertEquals(3, menu.getCarried().getCount());
    }

    @Test
    void reboundTargetIsNeverWrittenOrUsedToReplenishSource() {
        var source = plan(10, 6);
        var current = plan(0, 4).slot();
        var target = new SlotMutationPlan(menu, current, new Object(), 0, ItemStack.EMPTY);
        var recovery = rollback((m, slot, snapshot, description) -> {
            assertSame(source.slot(), slot);
            slot.set(snapshot);
        });
        assertThrows(IllegalStateException.class, () ->
            recovery.rollbackQuickMoveTransaction(source, ItemStack.EMPTY, List.of(target)));
        assertTrue(source.slot().getItem().isEmpty());
        assertEquals(4, current.getItem().getCount());
    }
}
