package com.salts_inventory_update.internal.desktop;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class PartialRecipeAllocationTest {
    private static int[] allocate(boolean[][] accepts, int[] counts) {
        return PartialRecipeAllocation.allocate(accepts.length, counts, (row, source) -> accepts[row][source]);
    }

    @Test void keepsSourcePreferenceAndMaximumCardinalityAcrossAllSmallRecipes() {
        // Compare the compressed matcher with an explicit unit-by-unit reference.
        boolean[][] accepts = new boolean[3][3];
        int[] counts = new int[3];
        for (int flags = 0; flags < 512; flags++) {
            for (int row = 0; row < 3; row++) for (int source = 0; source < 3; source++) {
                accepts[row][source] = (flags & (1 << (row * 3 + source))) != 0;
            }
            for (int supply = 0; supply < 27; supply++) {
                counts[0] = supply % 3;
                counts[1] = supply / 3 % 3;
                counts[2] = supply / 9;
                assertArrayEquals(reference(accepts, counts), allocate(accepts, counts));
            }
        }
    }

    private static int[] reference(boolean[][] accepts, int[] counts) {
        var units = new java.util.ArrayList<Integer>();
        for (int source = 0; source < counts.length; source++) {
            for (int i = 0; i < counts[source]; i++) units.add(source);
        }
        int[] owners = new int[units.size()];
        java.util.Arrays.fill(owners, -1);
        for (int row = 0; row < accepts.length; row++) {
            assign(row, accepts, units, owners, new boolean[units.size()]);
        }
        int[] result = new int[accepts.length];
        java.util.Arrays.fill(result, -1);
        for (int i = 0; i < units.size(); i++) if (owners[i] >= 0) result[owners[i]] = units.get(i);
        return result;
    }

    private static boolean assign(int row, boolean[][] accepts, java.util.List<Integer> units, int[] owners, boolean[] seen) {
        for (int i = 0; i < units.size(); i++) {
            if (seen[i] || !accepts[row][units.get(i)]) continue;
            seen[i] = true;
            if (owners[i] < 0 || assign(owners[i], accepts, units, owners, seen)) {
                owners[i] = row;
                return true;
            }
        }
        return false;
    }

    @Test void fullStacksStopCandidateDiscoveryAtTheFirstCompatibleSource() {
        int[] counts = new int[8192 * 17];
        java.util.Arrays.fill(counts, 64);
        int[] visits = {0};
        assertArrayEquals(new int[9], PartialRecipeAllocation.allocate(9, counts, (row, source) -> {
            visits[0]++;
            return true;
        }));
        assertEquals(9, visits[0]);
        counts[counts.length - 1] = -1;
        assertThrows(IllegalArgumentException.class, () -> PartialRecipeAllocation.allocate(9, counts, (row, source) -> true));
    }

    @Test void reassignsFlexibleIngredientForSpecificIngredient() {
        assertArrayEquals(new int[]{1, 0}, allocate(new boolean[][]{{true, true}, {true, false}}, new int[]{1, 1}));
    }
    @Test void missingIngredientsDoNotPreventAvailableIngredients() {
        assertArrayEquals(new int[]{0, -1, 1}, allocate(new boolean[][]{{true, false}, {false, false}, {false, true}}, new int[]{1, 2}));
    }
    @Test void oneStackCanFillSeveralSlotsWithoutOverAllocation() {
        int[] assigned = allocate(new boolean[][]{{true}, {true}, {true}}, new int[]{2});
        assertEquals(2, java.util.Arrays.stream(assigned).filter(index -> index == 0).count());
        assertEquals(1, java.util.Arrays.stream(assigned).filter(index -> index == -1).count());
    }
    @Test void emptySupplyAndEmptyRecipeAreSupported() {
        assertArrayEquals(new int[]{-1, -1}, allocate(new boolean[][]{{}, {}}, new int[]{}));
        assertArrayEquals(new int[]{}, allocate(new boolean[][]{}, new int[]{64}));
    }
    @Test void limitsAndInvalidCountsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> allocate(new boolean[10][0], new int[0]));
        assertThrows(IllegalArgumentException.class, () -> allocate(new boolean[][]{{true}}, new int[]{-1}));
    }
}
