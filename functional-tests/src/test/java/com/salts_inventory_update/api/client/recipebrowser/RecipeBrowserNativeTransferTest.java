package com.salts_inventory_update.api.client.recipebrowser;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipeBrowserNativeTransferTest {
    private static final RecipeBrowserTransferRect BUTTON = new RecipeBrowserTransferRect(1, 2, 12, 12);
    private static final RecipeBrowserTransferSlot INPUT = new RecipeBrowserTransferSlot(0, 3, List.of());

    @Test void nativeActionsCannotClaimSlotTransfers() {
        var action = new RecipeBrowserNativeTransfer.Action(true, List::of, ignored -> fail("Constructing a plan must not send"));
        assertThrows(IllegalArgumentException.class,
                () -> new RecipeBrowserTransferPlan(BUTTON, List.of(3), List.of(), action));
        assertThrows(IllegalArgumentException.class,
                () -> new RecipeBrowserTransferPlan(BUTTON, List.of(), List.of(INPUT), action));
        assertThrows(NullPointerException.class, () -> new RecipeBrowserNativeTransfer.Action(false, List::of, null));
        assertThrows(NullPointerException.class, () -> new RecipeBrowserNativeTransfer.Action(false, null, ignored -> {}));
    }

    @Test void previewIsSideEffectFreeAndShiftIsForwarded() {
        var requests = new ArrayList<Boolean>();
        var plan = new RecipeBrowserTransferPlan(BUTTON, List.of(), List.of(),
                new RecipeBrowserNativeTransfer.Action(true, List::of, requests::add));
        assertTrue(plan.nativeAction().enabled());
        assertNull(plan.nativeAction().feedback());
        assertTrue(plan.nativeAction().tooltip().get().isEmpty());
        assertTrue(requests.isEmpty());
        plan.nativeAction().transfer().accept(false);
        plan.nativeAction().transfer().accept(true);
        assertEquals(List.of(false, true), requests);
    }

    @Test void partialAndBlockedTransfersCanBothExplainMissingSlots() {
        assertThrows(NullPointerException.class, () -> new RecipeBrowserNativeTransfer.Feedback(0, null));
        for (boolean enabled : List.of(true, false)) {
            var drawn = new ArrayList<Integer>();
            var feedback = new RecipeBrowserNativeTransfer.Feedback(0x80FF0000,
                    (graphics, x, y, mouseX, mouseY) -> drawn.addAll(List.of(x, y, mouseX, mouseY)));
            var action = new RecipeBrowserNativeTransfer.Action(enabled, List::of, ignored -> fail("Hover must not send"), feedback);
            var plan = new RecipeBrowserTransferPlan(BUTTON, List.of(), List.of(), action);
            assertEquals(enabled, plan.nativeAction().enabled());
            assertEquals(0x80FF0000, plan.nativeAction().feedback().buttonColor());
            assertTrue(drawn.isEmpty());
            plan.nativeAction().feedback().overlay().render(null, 4, 23, 62, 71);
            assertEquals(List.of(4, 23, 62, 71), drawn);
        }
    }

    @Test void ordinaryTransfersKeepAnIndependentSnapshot() {
        var slots = new ArrayList<>(List.of(3));
        var inputs = new ArrayList<>(List.of(INPUT));
        var plan = new RecipeBrowserTransferPlan(BUTTON, slots, inputs);
        slots.clear();
        inputs.clear();
        assertNull(plan.nativeAction());
        assertEquals(List.of(3), plan.recipeSlotIds());
        assertEquals(List.of(INPUT), plan.requirements());
    }
}
