package com.salts_inventory_update.compat.recipebrowser;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RecipeOrderTest {
    @Test void bookmarkThenCraftabilityPreserveOriginalTiesAndQueryEachEntryOnce() {
        var recipes = new ArrayList<>(List.of(1, 5, 2, 6, 4, 3));
        int[] queries = {0, 0};
        RecipeOrder.prioritize(recipes, id -> { queries[0]++; return id > 3; },
            id -> { queries[1]++; return id % 2 == 0; });
        assertEquals(List.of(6, 4, 5, 2, 1, 3), recipes);
        assertEquals(6, queries[0]);
        assertEquals(6, queries[1]);
    }
}
