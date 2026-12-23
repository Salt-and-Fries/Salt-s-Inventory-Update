package com.salts_inventory_update.compat.pocket;

/** A virtual cell action. The server resolves the item and quantity using its own handler. */
record PocketAction(int index, boolean shift, boolean ctrl, boolean right, boolean drop) {
    static int cell(double x, double y) {
        // Upstream draws 34x36 buttons with a two-pixel gutter on each axis.
        x -= 8;
        y -= 19;
        if (!(x >= 0 && x < 144 && y >= 0 && y < 76) || x % 36 >= 34 || y % 38 >= 36) return -1;
        return (int) (y / 38) * 4 + (int) (x / 36);
    }

    byte[] encode() {
        return new byte[] {(byte) index,
                (byte) ((shift ? 1 : 0) | (ctrl ? 2 : 0) | (right ? 4 : 0) | (drop ? 8 : 0))};
    }

    static PocketAction decode(byte[] bytes, int size, boolean allowDrop) {
        if (bytes.length != 2 || bytes[0] < 0 || bytes[0] >= size || (bytes[1] & 0xf0) != 0) return null;
        int flags = bytes[1];
        boolean drop = (flags & 8) != 0;
        if (drop && (!allowDrop || (flags & 5) != 0)) return null;
        return new PocketAction(bytes[0], (flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, drop);
    }
}
