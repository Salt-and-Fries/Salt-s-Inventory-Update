package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.protocol.DesktopProtocol;
import java.util.Arrays;

/** Maximum-cardinality ingredient matching, including recipes which lack some ingredients. */
public final class PartialRecipeAllocation {
    private static final int MAX_SOURCES = DesktopProtocol.MAX_OPEN_SESSION_ITEMS * (DesktopProtocol.MAX_DESKTOP_SESSIONS + 1);

    private PartialRecipeAllocation() { }

    @FunctionalInterface
    public interface Matcher {
        boolean accepts(int ingredient, int source);
    }

    /** Returns the supplying source index per ingredient, or -1 for a missing ingredient. */
    public static int[] allocate(int ingredients, int[] sourceCounts, Matcher matcher) {
        DesktopProtocol.requireCount("ingredients", ingredients, 9);
        DesktopProtocol.requireCount("sources", sourceCounts.length, MAX_SOURCES);
        for (int count : sourceCounts) {
            if (count < 0) throw new IllegalArgumentException("Negative ingredient supply");
        }

        // With N ingredients at most N-1 units can already be taken. A search
        // will always stop within the first N compatible units of its row.
        // Store those units in source order, encoding each as (source, offset).
        int[][] candidates = new int[ingredients][ingredients];
        for (int row = 0; row < ingredients; row++) {
            int found = 0;
            Arrays.fill(candidates[row], -1);
            for (int source = 0; source < sourceCounts.length && found < ingredients; source++) {
                if (sourceCounts[source] == 0 || !matcher.accepts(row, source)) continue;
                int count = Math.min(sourceCounts[source], ingredients - found);
                for (int unit = 0; unit < count; unit++) {
                    candidates[row][found++] = source * ingredients + unit;
                }
            }
        }

        int[] assigned = new int[ingredients];
        Arrays.fill(assigned, -1);
        boolean[] visited = new boolean[ingredients];
        for (int row = 0; row < ingredients; row++) {
            Arrays.fill(visited, false);
            augment(row, candidates, assigned, visited);
        }
        for (int row = 0; row < ingredients; row++) {
            if (assigned[row] >= 0) assigned[row] /= ingredients;
        }
        return assigned;
    }

    private static boolean augment(int row, int[][] candidates, int[] assigned, boolean[] visited) {
        if (visited[row]) return false;
        visited[row] = true;
        for (int unit : candidates[row]) {
            if (unit < 0) break;
            int owner = 0;
            while (owner < assigned.length && assigned[owner] != unit) owner++;
            if (owner == assigned.length || augment(owner, candidates, assigned, visited)) {
                assigned[row] = unit;
                return true;
            }
        }
        return false;
    }
}
