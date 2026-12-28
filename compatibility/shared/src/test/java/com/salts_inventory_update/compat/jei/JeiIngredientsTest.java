package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import java.util.AbstractList;
import java.util.LinkedList;
import java.util.List;
import java.util.RandomAccess;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JeiIngredientsTest {
    @Test void ownerRespectsProviderSettingsAndLeavesRendererLinesIntact() {
        var owner = Component.literal("ExperienceLib").withStyle(net.minecraft.ChatFormatting.BLUE);
        List<Component> lines = List.of(Component.literal("Experience"));
        assertSame(lines, JeiIngredients.withOwner(lines, Optional.empty()));
        var result = JeiIngredients.withOwner(lines, Optional.of(owner));
        assertEquals(1, lines.size());
        assertEquals(2, result.size());
        assertSame(lines.get(0), result.get(0));
        assertSame(owner, result.get(1));
        assertSame(result, JeiIngredients.withOwner(result, Optional.of(Component.literal("ExperienceLib"))));
    }

    private static final class Snapshot extends AbstractList<Integer> implements RandomAccess {
        int reads;
        @Override public int size() { return 10_000; }
        @Override public Integer get(int index) {
            java.util.Objects.checkIndex(index, size());
            reads++;
            return index;
        }
    }

    @Test void scrollingReadsOnlyTheVisiblePage() {
        var type = new Object();
        var source = new Snapshot();
        var entries = new JeiIngredients("items", type, source);
        assertEquals(10_000, entries.size());
        assertEquals(0, source.reads);
        for (int i = 9_920; i < 10_000; i++)
            assertEquals(new RecipeBrowserEntry("items", type, i), entries.get(i));
        assertEquals(80, source.reads);
        assertThrows(IndexOutOfBoundsException.class, () -> entries.get(10_000));
    }

    @Test void freshQueriesKeepIngredientIdentityAndRecordEqualityWithoutSharingResults() {
        var type = new Object();
        var ingredient = new Object();
        var first = new JeiIngredients("items", type, List.of(ingredient));
        var next = new JeiIngredients("items", type, List.of());
        assertTrue(next.isEmpty());
        var hit = first.get(0);
        assertSame(type, hit.type());
        assertSame(ingredient, hit.ingredient());
        assertEquals(hit, first.get(0));
        assertThrows(UnsupportedOperationException.class, () -> first.remove(0));
    }

    @Test void sequentialResultsRetainPublisherOrder() {
        var entries = new JeiIngredients("fluids", "fluid", new LinkedList<>(List.of("lava", "water")));
        assertEquals("water", entries.get(1).ingredient());
        assertEquals("lava", entries.get(0).ingredient());
    }
}
