package com.salts_inventory_update.compat.neural;

import net.minecraft.util.FormattedCharSequence;
import org.apache.commons.lang3.mutable.MutableFloat;

/** Placebo shares one animation budget over all lines. Vanilla visits each
 * line once, while desktop compositing can replay a line into several clips. */
public final class NeuralText {
    private NeuralText() {}

    public static FormattedCharSequence replay(FormattedCharSequence original, MutableFloat budget) {
        return new FormattedCharSequence() {
            private float start = Float.NaN;

            @Override public boolean accept(net.minecraft.util.FormattedCharSink sink) {
                if (Float.isNaN(start)) {
                    start = budget.floatValue();
                    return original.accept(sink);
                }
                float remaining = budget.floatValue();
                budget.setValue(start);
                try {
                    return original.accept(sink);
                } finally {
                    budget.setValue(remaining);
                }
            }
        };
    }
}
