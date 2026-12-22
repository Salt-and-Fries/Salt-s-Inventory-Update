package com.salts_inventory_update.compat.sophisticated.client;

/** TankScreen uses these native offsets from its left and top edges on all five targets. */
final class TankPanel {
    static final int WIDTH = 162;
    static final int GAUGE_X = 7;
    static final int GAUGE_Y = 17;
    static final int GAUGE_WIDTH = 18;
    static final int GAUGE_HEIGHT = 90;
    static final int HEIGHT = GAUGE_Y + GAUGE_HEIGHT;

    private int button = -1;

    // The native menu creates these four slots once. Their live x/y values may already
    // contain the previous window offset when Minecraft rebuilds the screen after resize.
    static int itemX(int index) { return 32 - GAUGE_X + index % 2 * 21; }
    static int itemY(int index) { return 58 + index / 2 * 32; }

    static boolean overGauge(int contentX, int contentY, double x, double y) {
        return x >= contentX && x < contentX + GAUGE_WIDTH
            && y >= contentY + GAUGE_Y && y < contentY + HEIGHT;
    }

    boolean press(int contentX, int contentY, double x, double y, int pressedButton) {
        if (!overGauge(contentX, contentY, x, y)) return false;
        button = pressedButton;
        return true;
    }

    boolean active() {
        return button >= 0;
    }

    boolean release(int contentX, int contentY, double x, double y, int releasedButton, int carried) {
        boolean samePress = active() && button == releasedButton;
        cancel();
        return samePress && carried <= 1 && overGauge(contentX, contentY, x, y);
    }

    void cancel() {
        button = -1;
    }
}
