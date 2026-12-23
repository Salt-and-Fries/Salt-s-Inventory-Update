package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Keep the publisher's taller material browser attached to the smelter.
 * On compact viewports the complete work area must scroll as one piece. */
final class ForbiddenLayouts {
    private static final DesktopWindowBounds MATERIALS = new DesktopWindowBounds(-135, 0, 133, 186);
    private static final DesktopWindowBounds FURNACE = new DesktopWindowBounds(0, 14, 176, 113);

    private static final DesktopWindowBounds WAND = new DesktopWindowBounds(0, 17, 176, 117);
    private static final DesktopWindowBounds EDIT = new DesktopWindowBounds(176, 22, 34, 24);
    private static final DesktopWindowBounds SPELLS = new DesktopWindowBounds(176, 50, 34, 24);

    private ForbiddenLayouts() {}

    static DesktopNativeLayout wand(int width, int title, DesktopInsets insets) {
        int body = Math.max(WAND.width(), title + 36);
        int offset = (body - WAND.width()) / 2;
        var layout = DesktopNativeLayout.builder().canvas(body, WAND.height()).keep("machine", WAND, offset, 0);
        int edge = body + insets.horizontal();
        int edit = EDIT.y() - WAND.y(), spells = SPELLS.y() - WAND.y();
        // Reserve the longest active ribbon on either tab. Empty space
        // between their silhouettes does not become an invisible button.
        if (width >= edge + EDIT.width()) {
            return layout.exterior("wand", EDIT, edge, insets.top() + edit)
                    .exterior("spells", SPELLS, edge, insets.top() + spells).build();
        }
        return layout.keep("wand", EDIT, body, edit).keep("spells", SPELLS, body, spells).build();
    }

    static DesktopNativeLayout clibano(int width, int height, DesktopInsets insets) {
        if (width >= FURNACE.width() + insets.horizontal() - MATERIALS.x()
                && height >= Math.max(MATERIALS.height(), FURNACE.height() + insets.vertical())) {
            return DesktopNativeLayout.builder().scrollable(false)
                    .keep("furnace", FURNACE, 0, 0)
                    .exterior("materials", MATERIALS, MATERIALS.x(), 0).build();
        }
        return DesktopNativeLayout.builder().scrollable(true)
                .keep("materials", MATERIALS, 0, 0)
                .keep("furnace", FURNACE, -MATERIALS.x(), (MATERIALS.height() - FURNACE.height()) / 2).build();
    }
}
