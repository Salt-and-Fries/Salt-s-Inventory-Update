package com.salts_inventory_update.api.client.recipebrowser;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class RecipeIngredientMatcherTest {
    private record Stack(String name, int count) {}
    private static final Stack OAK = new Stack("oak", 1);
    private static final Stack BIRCH = new Stack("birch", 1);

    @Test void reassignsAmbiguousAlternativeInsteadOfGreedilyFailing() {
        var inputs = List.of(List.of(OAK, BIRCH), List.of(OAK));
        assertEquals(List.of(), RecipeIngredientMatcher.missing(
            List.of(OAK, BIRCH), inputs, Stack::name, Stack::count, true));
    }

    @Test void missingUnrelatedItemDoesNotLeaveAFalseRedCell() {
        var inputs = List.of(List.of(OAK, BIRCH), List.of(OAK), List.of(new Stack("iron", 1)));
        assertEquals(List.of(2), RecipeIngredientMatcher.missing(
            List.of(OAK, BIRCH), inputs, Stack::name, Stack::count, true));
    }

    @Test void partialMatchReassignsChainsAndNeverReusesAUnit() {
        var spruce = new Stack("spruce", 1);
        var inputs = List.of(List.of(OAK, BIRCH), List.of(BIRCH, spruce), List.of(OAK), List.of(spruce));
        assertEquals(List.of(3), RecipeIngredientMatcher.missing(
            List.of(OAK, BIRCH, spruce), inputs, Stack::name, Stack::count, true));
        assertEquals(List.of(2, 3), RecipeIngredientMatcher.missing(
            List.of(OAK, BIRCH), inputs, Stack::name, Stack::count, true));
    }

    @Test void combinesSplitStacksWithoutMixingVariantsOrPartiallyConsumingFailedOptions() {
        var oakPair = new Stack("oak", 2);
        var birchPair = new Stack("birch", 2);
        assertEquals(List.of(0), RecipeIngredientMatcher.missing(
            List.of(OAK, BIRCH), List.of(List.of(oakPair, birchPair), List.of(OAK)), Stack::name, Stack::count, true));
        assertEquals(List.of(), RecipeIngredientMatcher.missing(
            List.of(OAK, BIRCH, BIRCH), List.of(List.of(oakPair, birchPair), List.of(OAK)), Stack::name, Stack::count, true));
    }

    @Test void displayAllowsVariableAmountButTransferUsesServerCountContract() {
        var inputs = List.of(List.of(new Stack("oak", 2), BIRCH), List.of(BIRCH));
        assertEquals(List.of(1), RecipeIngredientMatcher.missing(List.of(BIRCH), inputs, Stack::name, Stack::count, false));
        assertEquals(List.of(0), RecipeIngredientMatcher.missing(List.of(BIRCH), inputs, Stack::name, Stack::count, true));
    }

    @Test void emptyAndOversubscribedInputsRemainMissing() {
        assertEquals(List.of(0, 2), RecipeIngredientMatcher.missing(
            List.of(OAK), List.of(List.of(), List.of(OAK), List.of(OAK)), Stack::name, Stack::count, true));
        var contested = Collections.nCopies(128, List.of(OAK, BIRCH));
        assertEquals(126, RecipeIngredientMatcher.missing(
            List.of(OAK, BIRCH), contested, Stack::name, Stack::count, true).size());
    }

    @Test void largeSupplyDoesNotWrap() {
        var full = new Stack("oak", Integer.MAX_VALUE);
        assertEquals(List.of(), RecipeIngredientMatcher.missing(
            List.of(OAK, full), List.of(List.of(full)), Stack::name, Stack::count, true));
    }
}
