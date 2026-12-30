package com.salts_inventory_update.compat.client;

import com.salts_inventory_update.api.client.desktop.DesktopControlState;

/** Coordinates shared by the standard and native-view Core control sheets. */
public final class DesktopControlSprites {
    public static final int SIZE = 11;
    public static final int HEIGHT = 3 * SIZE;

    private DesktopControlSprites() { }

    public record Sprite(int column, int row) {
        public int sourceX() { return column * SIZE; }
        public int sourceY() { return row * SIZE; }
    }

    /** The manager supplies Transfer's captured mode, even if Shift changes before release. */
    public static Sprite sprite(DesktopControlState state) {
        return sprite(state, state.selected(), state.hovered() || state.keyboardFocused());
    }

    public static Sprite sprite(DesktopControlState state, boolean shiftDown) {
        return sprite(state, shiftDown, state.hovered());
    }

    private static Sprite sprite(DesktopControlState state, boolean shiftDown, boolean hovered) {
        int column = switch (state.control()) {
            case FOCUS -> 0;
            case SORT_INVENTORY -> 1;
            case CLOSE -> 2;
            case ELLIPSIS -> 3;
            case LOCK -> state.selected() ? 5 : 4;
            case PIN -> state.selected() ? 7 : 6;
            case LINK -> 9;
            case SORT_WINDOWS -> shiftDown && state.enabled() ? 11 : 10;
            case RESIZE_GRIP -> throw new IllegalArgumentException("Resize grip is not a button sprite");
        };
        // Pin/lock state has its own column. Only focus, link and the open menu
        // latch the pressed row, just as Core's ordinary window controls do.
        boolean latched = state.selected() && switch (state.control()) {
            case FOCUS, LINK, ELLIPSIS -> true;
            default -> false;
        };
        int row = !state.enabled() ? 0 : state.pressed() || latched ? 2 : hovered ? 1 : 0;
        return new Sprite(column, row);
    }
}
