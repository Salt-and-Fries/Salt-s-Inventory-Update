package com.salts_inventory_update.compat.modular;

import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import java.util.List;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.util.FormattedCharSequence;

/** A module editor's current help popup. Keep the original wrapped lines, highlight and
 * colours, but draw the text box in the desktop tooltip pass outside the body clip. */
public interface RouterHelp {
    Popup siu$popup();

    final class Popup {
        private int mouseX, mouseY, border, background, foreground;
        private Rect2i region;
        private List<?> lines = List.of();

        public void begin(int x, int y) {
            mouseX = x;
            mouseY = y;
            lines = List.of();
        }

        public void show(Rect2i region, int border, int background, int foreground, List<?> lines) {
            this.region = region;
            this.border = border;
            this.background = background;
            this.foreground = foreground;
            this.lines = lines;
        }

        boolean draw(DesktopRenderContext<?, ?> context, int x, int y) {
            if (lines.isEmpty()) return false;
            var font = context.minecraft().font;
            int width = 0;
            for (var line : lines) {
                width = Math.max(width, line instanceof String s ? font.width(s) : font.width((FormattedCharSequence) line));
            }
            width += 8;
            int height = lines.size() * font.lineHeight + 8;
            int availableWidth = context.environment().viewportWidth() - 2;
            int availableHeight = context.environment().viewportHeight() - 2;
            float scale = Math.min(1F, Math.min((float) availableWidth / width, (float) availableHeight / height));
            if (scale <= 0) return false;
            int w = (int) Math.ceil(width * scale), h = (int) Math.ceil(height * scale);
            int origin = x + region.getX() - mouseX;
            int left = origin + region.getWidth() + 8;
            if (left + w > availableWidth) left = origin - w - 8;
            left = Math.max(1, Math.min(left, availableWidth - w));
            int top = Math.max(1, Math.min(y + region.getY() - mouseY, availableHeight - h));
            int boxWidth = width;
            context.withTransform(left, top, scale, () -> {
                context.fill(0, 0, boxWidth + 1, height + 1, border);
                context.fill(1, 1, boxWidth, height, background);
                int row = 4;
                for (var line : lines) {
                    if (line instanceof String text) context.rawGraphics().text(font, text, 4, row, foreground);
                    else context.rawGraphics().text(font, (FormattedCharSequence) line, 4, row, foreground);
                    row += font.lineHeight;
                }
            });
            return true;
        }
    }
}
