package com.salts_inventory_update.compat.powah;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.powah.PowahWindows.Kind;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;

/** Native machine pixels use content coordinates. Attached buttons use frame coordinates. */
final class PowahLayout {
    static final DesktopInsets INSETS = new DesktopInsets(7, 25, 7, 7);
    private static final String BUTTONS = "lollipop:textures/gui/container/button_ov.png";

    private PowahLayout() { }

    static DesktopNativeLayout compose(Kind kind, int titleWidth,
            Function<Atlas, List<DesktopWindowBounds>> masks) {
        int width = Math.max(kind.width, titleWidth + 48);
        int canvas = width - INSETS.horizontal();
        int bodyX = (canvas - kind.bodyWidth()) / 2;
        String art = "powah:textures/gui/container/" + kind.art + ".png";
        var builder = DesktopNativeLayout.builder().canvas(canvas, kind.bodyHeight)
            .region(new Atlas(art, 0, 0, kind.bodyWidth(), kind.bodyHeight)
                .region(masks, "native-machine", 0, 0, bodyX, 0, false));
        if (kind != Kind.CABLE) {
            builder.region(new Atlas(BUTTONS, 0, 0, 23, 25)
                .region(masks, "native-energy-faces", 176, 4, width - 1, INSETS.top() + 4, true));
            builder.region(new Atlas(BUTTONS, 23, 0, 15, 16)
                .region(masks, "native-redstone", 176, 30, width - 1, INSETS.top() + 30, true));
        }
        if (kind == Kind.REACTOR) {
            builder.region(new Atlas(art, 209, 0, 15, 16)
                .region(masks, "native-generation-mode", -15, 6, -14, INSETS.top() + 6, true));
        }
        return builder.scrollable(false).build();
    }

    // Powah renders in logical 256x256 atlas coordinates, even with an HD pack.
    static int texel(int coordinate, int resolution) {
        return (coordinate * 2 + 1) * resolution / 512;
    }

    record Atlas(String path, int x, int y, int width, int height) {
        private DesktopNativeRegion region(Function<Atlas, List<DesktopWindowBounds>> masks, String id,
                int sx, int sy, int dx, int dy, boolean exterior) {
            var source = new DesktopWindowBounds(sx, sy, width, height);
            var cuts = masks.apply(this).stream()
                .map(b -> new DesktopWindowBounds(sx + b.x(), sy + b.y(), b.width(), b.height())).toList();
            return new DesktopNativeRegion(id, source, dx, dy, true, cuts, exterior);
        }

        /** Transparent runs exclude both the captured world and pointer input. Merge adjacent identical runs. */
        List<DesktopWindowBounds> cutouts(int imageWidth, int imageHeight, IntBinaryOperator pixel) {
            record Run(int start, int length) { }
            var cuts = new ArrayList<DesktopWindowBounds>();
            var active = new LinkedHashMap<Run, DesktopWindowBounds>();
            for (int row = 0; row < height; row++) {
                int py = texel(y + row, imageHeight);
                var next = new LinkedHashMap<Run, DesktopWindowBounds>();
                for (int col = 0; col < width;) {
                    int first = col;
                    while (col < width && (pixel.applyAsInt(texel(x + col, imageWidth), py) >>> 24) == 0) col++;
                    if (first == col) {
                        col++;
                        continue;
                    }
                    var run = new Run(first, col - first);
                    var old = active.remove(run);
                    int top = old == null ? row : old.y();
                    next.put(run, new DesktopWindowBounds(first, top, run.length(), row - top + 1));
                }
                cuts.addAll(active.values());
                active = next;
            }
            cuts.addAll(active.values());
            return List.copyOf(cuts);
        }
    }
}
