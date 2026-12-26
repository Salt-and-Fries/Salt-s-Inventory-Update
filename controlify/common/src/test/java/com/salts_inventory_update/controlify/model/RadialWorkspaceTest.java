package com.salts_inventory_update.controlify.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RadialWorkspaceTest {
    private static RadialWorkspace<String> workspace() {
        return new RadialWorkspace<>("player", "character");
    }

    @Test void openingAnyUiShowsPlayerOnLeftAndOpenedUiOnRight() {
        var workspace = workspace();
        assertFalse(workspace.active());
        workspace.addAndOpen("chest", true);
        assertTrue(workspace.active());
        assertFalse(workspace.gameplayControls());
        assertEquals(RadialWorkspace.Mode.SIDE_BY_SIDE, workspace.mode());
        assertEquals("player", workspace.focused());
        assertEquals("chest", workspace.selected());
        assertEquals(List.of("player", "character", "chest"), workspace.windows());

        workspace.beginRadial();
        assertTrue(workspace.swapHighlighted());
        assertEquals("chest", workspace.focused());
        workspace.releaseRadial();
        workspace.addAndOpen("crafting", false);
        assertEquals("player", workspace.focused());
        assertEquals("crafting", workspace.selected());
        assertEquals(4, workspace.windows().size());
    }

    @Test void openingWorkspaceSelectsNewStorageAndCraftingWithoutReplacingThePlayerPair() {
        var workspace = workspace();
        workspace.openLatest(Set.of(), null);
        assertEquals("player", workspace.focused());
        assertEquals("character", workspace.selected());

        var beforeStorage = Set.copyOf(workspace.windows());
        workspace.register("storage", true);
        workspace.openLatest(beforeStorage, "character");
        assertEquals("storage", workspace.selected());

        var beforeCrafting = Set.copyOf(workspace.windows());
        workspace.register("crafting", false);
        workspace.openLatest(beforeCrafting, "storage");
        assertEquals("crafting", workspace.selected());
        assertEquals("player", workspace.focused());

        workspace.openLatest(Set.copyOf(workspace.windows()), "storage");
        assertEquals("storage", workspace.selected());
        workspace.openLatest(Set.copyOf(workspace.windows()), "removed");
        assertEquals("character", workspace.selected());
    }

    @Test void cyclingWithoutAnotherCandidateIsNotASelectionChange() {
        var workspace = workspace();
        workspace.open("character");
        assertFalse(workspace.cycleSelected(1));
        assertFalse(workspace.cycleSelected(-1));
        workspace.addAndOpen("chest", true);
        assertTrue(workspace.cycleSelected(1));
        assertEquals("character", workspace.selected());
        workspace.remove("chest");
        assertFalse(workspace.cycleSelected(-1));
    }

    @Test void bumpersWrapClockwiseAndCounterclockwiseWithoutSelectingCenter() {
        var workspace = workspace();
        workspace.register("furnace", true);
        workspace.addAndOpen("chest", true);
        assertEquals(List.of("character", "furnace", "chest"), workspace.radialOrder());
        workspace.cycleSelected(1);
        assertEquals("character", workspace.selected());
        workspace.cycleSelected(-1);
        assertEquals("chest", workspace.selected());
        workspace.cycleSelected(-1);
        assertEquals("furnace", workspace.selected());
        assertEquals("player", workspace.focused());

        workspace.beginRadial();
        workspace.swapHighlighted();
        workspace.releaseRadial();
        assertEquals("furnace", workspace.focused());
        for (int i = 0; i < 8; i++) {
            assertNotEquals(workspace.focused(), workspace.selected());
            workspace.cycleSelected(1);
        }
    }

    @Test void radialStickSelectsNearestWindowAndTriggerReleaseCommitsIt() {
        var workspace = workspace();
        for (int i = 0; i < 7; i++) {
            workspace.register("window" + i, true);
        }
        workspace.open("window6");
        assertTrue(workspace.beginRadial());
        assertFalse(workspace.gameplayControls());
        var order = workspace.radialOrder();
        for (int i = 0; i < order.size(); i++) {
            double angle = RadialWorkspace.radialAngle(i, order.size());
            workspace.pointStick(Math.cos(angle), Math.sin(angle), 0.2);
            assertEquals(order.get(i), workspace.highlighted().orElseThrow());
            assertFalse(workspace.tuckHighlighted());
        }
        workspace.pointStick(0, 0, 0.2);
        assertEquals("window6", workspace.highlighted().orElseThrow(), "Deadzone preserves the highlight");
        assertTrue(workspace.releaseRadial());
        assertEquals("window6", workspace.selected());
        assertEquals("player", workspace.focused());
        assertEquals(RadialWorkspace.Mode.SIDE_BY_SIDE, workspace.mode());
    }

    @Test void aSwapsCenterAndLeavesPlayerAvailableInTheRing() {
        var workspace = workspace();
        workspace.addAndOpen("chest", true);
        workspace.beginRadial();
        assertTrue(workspace.swapHighlighted());
        assertEquals("chest", workspace.focused());
        assertEquals("player", workspace.highlighted().orElseThrow());
        assertEquals(List.of("character", "player"), workspace.radialOrder());
        assertTrue(workspace.releaseRadial());
        assertEquals("chest", workspace.focused());
        assertEquals("player", workspace.selected());
    }

    @Test void reservedBottomSectorTucksAndNewContainersPreserveExistingWorkspace() {
        var workspace = workspace();
        workspace.addAndOpen("chest", true);
        workspace.beginRadial();
        workspace.swapHighlighted();
        workspace.pointStick(0.2, 1, 0.2);
        assertTrue(workspace.tuckHighlighted());
        assertTrue(workspace.highlighted().isEmpty());
        assertFalse(workspace.swapHighlighted());
        assertTrue(workspace.closeHighlighted().isEmpty());
        workspace.releaseRadial();
        assertEquals(RadialWorkspace.Mode.TUCKED_AWAY, workspace.mode());
        assertTrue(workspace.gameplayControls());
        assertTrue(workspace.active());
        var previousWindows = workspace.windows();
        workspace.addAndOpen("furnace", true);
        assertEquals(RadialWorkspace.Mode.TUCKED_AWAY, workspace.mode());
        assertEquals("chest", workspace.focused());
        assertEquals("player", workspace.selected());
        assertEquals(previousWindows, workspace.windows().subList(0, previousWindows.size()));
        assertTrue(workspace.windows().contains("furnace"));
        assertFalse(workspace.beginRadial());
        assertEquals(4, workspace.windows().size());
        assertTrue(workspace.restore());
        assertFalse(workspace.gameplayControls());
        assertEquals("chest", workspace.focused());
        assertEquals("player", workspace.selected());
        assertEquals(4, workspace.windows().size());
    }

    @Test void bClosesOnlyClosableHighlightedWindowAndProtectsMandatoryWindows() {
        var workspace = workspace();
        workspace.register("character", true);
        workspace.register("player", true);
        workspace.register("nonclosable", false);
        workspace.addAndOpen("chest", true);
        workspace.beginRadial();
        assertEquals("chest", workspace.closeHighlighted().orElseThrow());
        assertFalse(workspace.windows().contains("chest"));
        assertEquals("character", workspace.selected());
        assertTrue(workspace.closeHighlighted().isEmpty());
        assertFalse(workspace.remove("player"));
        assertFalse(workspace.remove("character"));
        workspace.retain(List.of());
        assertEquals(List.of("player", "character"), workspace.windows());
        assertFalse(workspace.closable("player"));
        assertFalse(workspace.closable("character"));
    }

    @Test void closingWorkspaceInEitherModePreservesAllNonclosableWindows() {
        for (boolean radial : List.of(false, true)) {
            var workspace = workspace();
            workspace.register("nonclosable", false);
            workspace.register("furnace", true);
            workspace.addAndOpen("chest", true);
            if (radial) workspace.beginRadial();
            assertEquals(List.of("furnace", "chest"), workspace.closeAll());
            assertFalse(workspace.active());
            assertTrue(workspace.gameplayControls());
            assertEquals(List.of("player", "character", "nonclosable"), workspace.windows());
            assertTrue(workspace.closeAll().isEmpty());
        }
    }

    @Test void externallyClosedFocusReturnsToPlayer() {
        var workspace = workspace();
        workspace.addAndOpen("chest", true);
        workspace.beginRadial();
        workspace.swapHighlighted();
        assertTrue(workspace.remove("chest"));
        assertEquals("player", workspace.focused());
        assertEquals("character", workspace.selected());
        assertNotEquals(workspace.focused(), workspace.highlighted().orElseThrow());
        workspace.register("furnace", true);
        assertEquals(List.of("furnace"), workspace.closeAll());
        assertFalse(workspace.active());
    }

    @Test void losingControllerWhilePointingAtTuckDoesNotCommitTheSelection() {
        var workspace = workspace();
        workspace.addAndOpen("chest", true);
        workspace.beginRadial();
        workspace.pointStick(0, 1, 0.2);
        assertTrue(workspace.tuckHighlighted());
        workspace.cancelRadial();
        assertFalse(workspace.tuckHighlighted());
        assertTrue(workspace.highlighted().isEmpty());
        assertEquals(RadialWorkspace.Mode.SIDE_BY_SIDE, workspace.mode());
        assertFalse(workspace.releaseRadial());
        assertEquals("chest", workspace.selected());
    }

    @Test void ringIsReusedOnRefreshAndInvalidatedOnMembershipAndFocusChanges() {
        var workspace = workspace();
        workspace.addAndOpen("chest", true);
        List<String> original = workspace.radialOrder();
        workspace.register("chest", false);
        workspace.retain(workspace.windows());
        assertSame(original, workspace.radialOrder());
        assertFalse(workspace.closable("chest"));
        workspace.beginRadial();
        workspace.swapHighlighted();
        assertEquals(List.of("character", "player"), workspace.radialOrder());
        assertEquals(List.of("character", "chest"), original);
        workspace.open("character");
        assertEquals(List.of("chest", "character"), workspace.radialOrder());
        workspace.register("table", true);
        assertEquals(List.of("chest", "character", "table"), workspace.radialOrder());
        workspace.retain(List.of("table"));
        assertEquals(List.of("character", "table"), workspace.radialOrder());
        workspace.register("chest", true);
        assertEquals(List.of("character", "table", "chest"), workspace.radialOrder());
        workspace.remove("table");
        assertEquals(List.of("character", "chest"), workspace.radialOrder());
        workspace.closeAll();
        assertEquals(List.of("character"), workspace.radialOrder());
    }

    @Test void controllerDeactivationPreservesBackingWindowsAndCollectionViewsAreImmutable() {
        var workspace = workspace();
        workspace.addAndOpen("chest", true);
        assertThrows(UnsupportedOperationException.class, () -> workspace.windows().clear());
        assertThrows(UnsupportedOperationException.class, () -> workspace.radialOrder().clear());
        workspace.deactivate();
        assertFalse(workspace.active());
        assertTrue(workspace.gameplayControls());
        assertEquals(List.of("player", "character", "chest"), workspace.windows());
    }
}
