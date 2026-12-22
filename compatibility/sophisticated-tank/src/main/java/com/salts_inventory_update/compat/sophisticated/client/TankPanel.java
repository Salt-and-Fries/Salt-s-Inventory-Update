package com.salts_inventory_update.compat.sophisticated.client;

/** TankScreen uses these native offsets from its left and top edges on all five targets. */
final class TankPanel {
    static final int WIDTH = 162;
    static final int GAUGE_X = 7;
    static final int GAUGE_Y = 17;
    static final int GAUGE_WIDTH = 18;
    static final int GAUGE_HEIGHT = 90;
    static final int HEIGHT = GAUGE_Y + GAUGE_HEIGHT;
    static final int CONTAINER_COUNT = 4;
    // MovingTankScreen anchors its native horse portrait and equipment to the inventory
    // label. Use the space beside the four bucket cells after separating the player grid.
    static final int HORSE_X = WIDTH - 88;
    static final int HORSE_Y = HEIGHT - 66;
    static final int HORSE_LABEL_X = GAUGE_X + HORSE_X + 98;
    static final int HORSE_LABEL_Y = HORSE_Y - 28;

    private int button = -1;

    // The native menu creates these four slots once. Their live x/y values may already
    // contain the previous window offset when Minecraft rebuilds the screen after resize.
    static int itemX(int index) { return index < CONTAINER_COUNT ? 32 - GAUGE_X + index % 2 * 21 : HORSE_X + 8; }
    static int itemY(int index) { return index < CONTAINER_COUNT ? 58 + index / 2 * 32 : HORSE_Y + 42; }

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
