package com.salts_inventory_update.controlify.input;

import java.util.Objects;
import java.util.UUID;

/** Owns controller navigation, immediate Back actions and the sort gesture for all versions. */
public final class WorkspaceInputRouter {
    public static final long DOUBLE_TAP_MILLIS = 350L;

    private final ControllerWorkspaceActions actions;
    private String controllerUid;
    private UUID pendingSortWindow;
    private long lastSortTapMillis;
    private boolean inventoryOwned;
    private boolean closePreviouslyDown;
    private boolean sideCloseOwned;
    private boolean triggerNeedsRelease;

    public WorkspaceInputRouter(ControllerWorkspaceActions actions) {
        this.actions = Objects.requireNonNull(actions, "actions");
    }

    /** Returns true when the sample must not reach the native inventory processor. */
    public boolean update(ControllerInputFrame frame, boolean inventoryDown, boolean inventoryPreviouslyDown) {
        boolean closeOwnsButtons = frame.closeDown() || closePreviouslyDown;
        boolean closePressed = frame.closeDown() && !closePreviouslyDown;
        closePreviouslyDown = frame.closeDown();
        if (sideCloseOwned || !actions.workspaceActive() || actions.tuckedAway()) {
            if (!frame.closeDown()) sideCloseOwned = false;
            resetSort();
            return true;
        }

        // Back has priority over any overlapping binding. In side view it closes everything.
        if (closePressed && !actions.radialActive()) {
            sideCloseOwned = true;
            resetSort();
            actions.closeWorkspace();
            return true;
        }

        boolean wheel = frame.leftTrigger() && !triggerNeedsRelease;
        boolean radialAtStart = actions.radialActive();
        if (wheel) {
            if (!radialAtStart) actions.enterRadial();
            actions.radialDirection(frame.leftStickX(), frame.leftStickY());
        }
        // A Back edge and wheel release can arrive together. Close the highlighted pane
        // before committing the remaining selection.
        if (closePressed) actions.closeHighlighted();
        if (!wheel && radialAtStart) actions.releaseRadial();

        if (wheel && !closeOwnsButtons) {
            if (frame.southPressed()) {
                actions.swapFocused();
                pendingSortWindow = null;
            }
            if (inventoryDown && !inventoryPreviouslyDown) {
                long now = frame.nowMillis();
                UUID focused = actions.focusedWindowId();
                boolean force = focused.equals(pendingSortWindow) && now >= lastSortTapMillis
                        && now - lastSortTapMillis <= DOUBLE_TAP_MILLIS;
                // An ordinary sort can move nothing, yet a forced second tap can still move items.
                actions.sortFocused(force);
                pendingSortWindow = force ? null : focused;
                lastSortTapMillis = now;
                inventoryOwned = true;
            }
        } else {
            pendingSortWindow = null;
            if (!radialAtStart && !closeOwnsButtons) {
                if (frame.leftBumperPressed()) actions.cycleSelected(-1);
                if (frame.rightBumperPressed()) actions.cycleSelected(1);
            }
        }

        // Consume the release too. Native Controlify must never click through into a new pane.
        boolean sortOwnsButtons = inventoryOwned;
        if (!inventoryDown) inventoryOwned = false;
        return wheel || radialAtStart || sortOwnsButtons || closeOwnsButtons;
    }

    public void reset() {
        workspaceOpened(false, false);
    }

    /** The processor misses releases while the screen is closed, so sample both bindings afresh. */
    public void workspaceOpened(boolean leftTriggerHeld, boolean closeHeld) {
        resetSort();
        triggerNeedsRelease = leftTriggerHeld;
        closePreviouslyDown = closeHeld;
        sideCloseOwned = closeHeld;
    }

    public boolean ownsController(String uid) {
        return uid.equals(controllerUid);
    }

    /** The first sample establishes held controls, never a new Back press or wheel selection. */
    public boolean attachController(String uid, boolean leftTriggerHeld, boolean closeHeld) {
        if (ownsController(uid)) return false;
        if (controllerUid != null) controllerLost();
        controllerUid = uid;
        workspaceOpened(leftTriggerHeld, closeHeld);
        return true;
    }

    /** Discard the previous device's gestures even when the window wheel is closed. */
    public void controllerLost() {
        boolean attached = controllerUid != null;
        controllerUid = null;
        reset();
        if (attached && actions.workspaceActive()) actions.cancelControllerInput();
    }

    /** Read the physical opening trigger before contextual input masks the navigation frame. */
    public void observeOpeningTrigger(boolean leftTriggerHeld) {
        if (!leftTriggerHeld) triggerNeedsRelease = false;
    }

    public boolean awaitingOpeningTriggerRelease() { return triggerNeedsRelease; }

    private void resetSort() {
        pendingSortWindow = null;
        inventoryOwned = false;
    }
}
