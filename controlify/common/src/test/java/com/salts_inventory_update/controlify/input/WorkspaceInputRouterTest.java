package com.salts_inventory_update.controlify.input;

import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorkspaceInputRouterTest {
    @Test
    void controllerLossCancelsSideInputAndWheelWithoutCommitting() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        router.attachController("first", false, false);
        router.controllerLost();
        assertEquals(1, actions.cancellations);
        router.attachController("second", false, false);
        router.update(frame(true, false, false, false, false, 0), false, false);
        assertTrue(actions.radial);
        router.controllerLost();
        router.update(frame(false, false, false, false, false, 10), false, false);
        assertEquals(2, actions.cancellations);
        assertFalse(actions.radial);
        assertEquals(0, actions.committed);
        actions.active = false;
        router.attachController("second", false, false);
        router.controllerLost();
        assertEquals(2, actions.cancellations);
    }

    @Test
    void incomingHeldBackAndTriggerRequireReleaseAcrossBothTypesOfHandoff() {
        for (boolean unplug : new boolean[] {false, true}) {
            Actions actions = new Actions();
            WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
            assertTrue(router.attachController("first", false, false));
            router.update(frame(true, false, false, false, false, 0), false, false);
            assertTrue(actions.radial);
            if (unplug) router.controllerLost();
            assertTrue(router.attachController("second", true, true));
            assertEquals(1, actions.cancellations);
            assertFalse(actions.radial);
            assertEquals(0, actions.committed);
            assertTrue(router.awaitingOpeningTriggerRelease());
            assertTrue(router.update(frame(true, false, false, false, true, 10), false, false));
            assertTrue(router.update(frame(true, false, false, false, false, 20), false, false));
            assertFalse(actions.radial);
            assertEquals(0, actions.closedAll);
            router.observeOpeningTrigger(false);
            assertFalse(router.awaitingOpeningTriggerRelease());
            assertFalse(router.attachController("second", false, true));
            assertTrue(router.update(frame(false, false, false, false, true, 30), false, false));
            assertEquals(1, actions.closedAll);
        }
    }

    @Test
    void triggerSelectsOnReleaseAndSuppressesNativeClickOnReleaseTick() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        assertTrue(router.update(frame(true, false, false, false, false, 0), false, false));
        assertTrue(actions.radial);
        assertTrue(router.update(frame(false, false, false, false, false, 10), false, false));
        assertFalse(actions.radial);
        assertEquals(1, actions.committed);
        assertFalse(router.update(frame(false, false, false, false, false, 20), false, false));
    }

    @Test
    void bumpersCycleOnlyTheSelectedSideAndSouthSwapsOnlyDuringRadial() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        assertFalse(router.update(frame(false, true, false, true, false, 0), false, false));
        assertEquals(-1, actions.steps);
        assertEquals(0, actions.swapped);
        assertFalse(router.update(frame(false, false, true, false, false, 10), false, false));
        assertEquals(0, actions.steps);
        assertTrue(router.update(frame(true, true, true, true, false, 20), false, false));
        assertEquals(0, actions.steps);
        assertEquals(1, actions.swapped);
    }

    @Test
    void opposingBumpersDoNotCancelInputByCyclingTwice() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        router.update(frame(false, true, true, false, false, 0), false, false);
        assertEquals(0, actions.cycles);
        router.update(frame(false, true, false, false, false, 1), false, false);
        assertEquals(1, actions.cycles);
    }

    @Test
    void simultaneousCloseAndTriggerReleaseClosesBeforeSelectionCommit() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        router.update(frame(true, false, false, false, false, 0), false, false);
        router.update(frame(false, false, false, false, true, 100), false, false);
        assertEquals("close,commit,", actions.order.toString());
    }

    @Test
    void closingFromSideViewDoesNotWaitForReleaseOrRepeatOnReopen() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        router.update(frame(false, false, false, false, true, 0), false, false);
        assertEquals(1, actions.closedAll);
        actions.active = true;
        router.workspaceOpened(false, true);
        assertTrue(router.update(frame(false, false, false, false, true, 1000), false, false));
        assertTrue(router.update(frame(false, false, false, false, false, 1100), false, false));
        assertEquals(1, actions.closedAll);
        assertEquals(0, actions.closedWindow);
    }

    @Test
    void releasingBackDuringGameplayAllowsImmediateNewPressAfterReopen() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        router.update(frame(false, false, false, false, true, 20), false, false);
        actions.active = true;
        router.workspaceOpened(false, false);
        assertTrue(router.update(frame(false, false, false, false, true, 2000), false, false));
        assertEquals(2, actions.closedAll);
    }

    @Test
    void tuckingAndInactivityPreventBackAndNavigation() {
        for (boolean tucked : new boolean[] {false, true}) {
            Actions actions = new Actions();
            actions.active = tucked;
            actions.tucked = tucked;
            WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
            assertTrue(router.update(frame(true, true, true, true, true, 0), false, false));
            assertTrue(router.update(frame(true, true, true, true, false, 100), false, false));
            assertEquals(0, actions.closedAll);
            assertEquals(0, actions.closedWindow);
            assertEquals(0, actions.swapped);
            assertEquals(0, actions.steps);
            assertFalse(actions.radial);
        }
    }

    @Test
    void leftStickUsesScreenCoordinatesAndIsPassedOnlyDuringRadial() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        router.update(new ControllerInputFrame(false, 0.5f, -0.8f, false, false, false, false, 0), false, false);
        assertEquals(0, actions.directionUpdates);
        router.update(new ControllerInputFrame(true, 0.5f, -0.8f, false, false, false, false, 20), false, false);
        assertEquals(1, actions.directionUpdates);
        assertEquals(0.5f, actions.x);
        assertEquals(-0.8f, actions.y);
    }

    @Test
    void configuredCloseOwnsOverlappingSouthAndBumperBindings() {
        Actions actions = new Actions();
        WorkspaceInputRouter router = new WorkspaceInputRouter(actions);
        router.update(frame(true, false, false, false, false, 0), false, false);
        router.update(frame(true, false, false, true, true, 10), false, false);
        assertEquals(0, actions.swapped);
        router.update(frame(true, false, false, false, false, 100), false, false);
        assertEquals(1, actions.closedWindow);
        router.update(frame(false, false, false, false, false, 200), false, false);
        router.update(frame(false, true, true, false, true, 300), false, false);
        assertEquals(0, actions.steps);
    }

    private static ControllerInputFrame frame(boolean trigger, boolean left, boolean right,
                                               boolean south, boolean close, long time) {
        return new ControllerInputFrame(trigger, 0, 0, left, right, south, close, time);
    }

    private static final class Actions implements ControllerWorkspaceActions {
        boolean active = true;
        boolean radial;
        boolean tucked;
        int committed;
        int swapped;
        int steps;
        int cycles;
        int closedWindow;
        int closedAll;
        int directionUpdates;
        float x;
        float y;
        StringBuilder order = new StringBuilder();

        @Override public boolean workspaceActive() { return active; }
        @Override public boolean radialActive() { return radial; }
        @Override public boolean tuckedAway() { return tucked; }
        @Override public void enterRadial() { radial = true; }
        @Override public void radialDirection(float x, float y) { this.x = x; this.y = y; directionUpdates++; }
        @Override public void releaseRadial() { radial = false; committed++; order.append("commit,"); }
        @Override public void cycleSelected(int steps) { this.steps += steps; cycles++; }
        @Override public void swapFocused() { swapped++; }
        @Override public void closeHighlighted() { closedWindow++; order.append("close,"); }
        @Override public void closeWorkspace() { closedAll++; active = false; }
        @Override public void restoreWorkspace() { tucked = false; }
        int cancellations;
        @Override public void cancelControllerInput() { radial = false; cancellations++; }
        @Override public boolean toggleWindowWheel() { return false; }
        @Override public boolean toggleRecipeWheel() { return false; }
        @Override public UUID focusedWindowId() { return fail("Unexpected sort"); }
        @Override public boolean sortFocused(boolean force) { fail("Unexpected sort"); return false; }
    }
}
