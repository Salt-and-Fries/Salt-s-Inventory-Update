package com.salts_inventory_update.client;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** All positions are relative to the unscrolled body. Painting and scrolling use the same rows. */
record InstructionsBody(List<Row> rows, int height) {
    static final int SECTION_GAP = 8;
    static final int LINE_HEIGHT = 10;
    static final int BIND_HEIGHT = 14;
    static final int INDENT = 4;
    private static final int ICON_SIZE = 11;
    private static final int BIND_GAP = 5;

    record Binding(String label, int x, int width) {}

    record Row(int y, int height, int textX, int textOffset, List<FormattedCharSequence> lines,
               List<Binding> bindings, @Nullable WindowControl control, boolean heading, int ruleStart) {}

    InstructionsBody {
        rows = List.copyOf(rows);
    }

    static InstructionsBody measure(InstructionsPage page, InstructionsPage.Metrics metrics, boolean browserInstalled) {
        Font font = metrics.font();
        int width = metrics.contentWidth();
        var rows = new ArrayList<Row>();
        int y = 0;
        for (var section : page.sections(browserInstalled)) {
            if (!rows.isEmpty()) y += SECTION_GAP;
            var title = wrap(font, section.title(), width);
            int headingHeight = Math.max(1, title.size()) * LINE_HEIGHT + 2;
            int ruleStart = title.size() == 1 ? font.width(section.title()) + 5 : width;
            rows.add(new Row(y, headingHeight, 0, 0, title, List.of(), null, true, ruleStart));
            y += headingHeight;
            for (var line : section.lines()) {
                int x = INDENT;
                int offset = 0;
                int minHeight = 0;
                var bindings = new ArrayList<Binding>();
                if (line.control() != null) {
                    x += ICON_SIZE + BIND_GAP + 2;
                    offset = 2;
                    minHeight = ICON_SIZE + 3;
                } else {
                    for (String key : line.resolvedBinds(metrics)) {
                        String label = font.plainSubstrByWidth(key, Math.max(1, width - x - 10));
                        int boxWidth = Math.max(18, font.width(label) + 10);
                        bindings.add(new Binding(label, x, boxWidth));
                        x += boxWidth + BIND_GAP;
                    }
                    if (!bindings.isEmpty()) {
                        x += 2;
                        minHeight = BIND_HEIGHT + 1;
                        offset = 3;
                        // A translated key name can occupy most of the row.
                        if (width - x < 40) {
                            x = INDENT;
                            offset = BIND_HEIGHT + 2;
                        }
                    }
                }
                var lines = wrap(font, line.text(), width - x);
                int height = Math.max(minHeight, offset + Math.max(1, lines.size()) * LINE_HEIGHT) + 2;
                rows.add(new Row(y, height, x, offset, lines, List.copyOf(bindings), line.control(), false, width));
                y += height;
            }
        }
        return new InstructionsBody(rows, y);
    }

    private static List<FormattedCharSequence> wrap(Font font, String text, int width) {
        return List.copyOf(font.split(Component.literal(text), Math.max(1, width)));
    }
}
