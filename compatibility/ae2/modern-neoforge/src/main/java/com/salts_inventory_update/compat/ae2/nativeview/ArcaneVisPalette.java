package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.PaletteColor;

/** Keep publisher colors when a resource pack changes AE2's stock light palette. */
public final class ArcaneVisPalette {
    private ArcaneVisPalette() {}

    public static int ink(AEBaseScreen<?> screen, int color) {
        if (!screen.isDesktopHosted()) return color;
        var style = screen.getStyle();
        if ((style.getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB() & 0xffffff) != 0x413f54
                || (style.getColor(PaletteColor.MUTED_TEXT_COLOR).toARGB() & 0xffffff) != 0x878fa5
                || (style.getColor(PaletteColor.ERROR).toARGB() & 0xffffff) != 0xce2401) return color;
        return switch (color) {
            case 0xc0ffff -> 0x144956; // price
            case 0x6e6eee -> 0x293687; // available
            case 0xee6e6e -> 0x8e1b27; // insufficient
            default -> color;
        };
    }
}
