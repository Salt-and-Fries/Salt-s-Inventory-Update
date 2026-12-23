package com.salts_inventory_update.compat.neural;

import net.minecraft.util.FormattedCharSequence;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class NeuralTextTest {
    @Test void layerAndClipReplaysSpendTheSharedAnimationBudgetOnce() {
        var ticks = new MutableFloat(4F);
        FormattedCharSequence spend = sink -> {
            if (ticks.floatValue() < 2F) return false;
            ticks.subtract(2F);
            return sink.accept(0, net.minecraft.network.chat.Style.EMPTY, 'W');
        };
        var top = NeuralText.replay(spend, ticks);
        var next = NeuralText.replay(spend, ticks);
        var hidden = NeuralText.replay(spend, ticks);
        var letters = new StringBuilder();
        net.minecraft.util.FormattedCharSink capture = (index, style, character) -> {
            letters.appendCodePoint(character);
            return true;
        };
        assertTrue(top.accept(capture));
        assertTrue(next.accept(capture));
        assertFalse(hidden.accept(capture));
        assertTrue(top.accept(capture));
        assertFalse(hidden.accept(capture));
        assertTrue(next.accept(capture));
        assertEquals("WWWW", letters.toString());
        assertThrows(IllegalStateException.class, () -> top.accept((i, s, c) -> {
            throw new IllegalStateException();
        }));
        assertEquals(0F, ticks.floatValue());
    }
}
