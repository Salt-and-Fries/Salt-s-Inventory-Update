package com.salts_inventory_update.compat.ae2.nativeview;

/** Geometry shared by Advanced AE's wired and handheld terminals. */
final class AdvancedAeLayout {
    private AdvancedAeLayout() {}

    static final int CATALOG_HEADER = 17;
    static final int ROW_HEIGHT = 18;
    private static final int SEARCH_ROW = 13;
    private static final int ENCODER_CONTROLS = 12;

    static int inset(Object owner) {
        return switch (owner.getClass().getName()) {
            case "net.pedroksl.advanced_ae.gui.QuantumCrafterTermMenu",
                 "net.pedroksl.advanced_ae.gui.QuantumCrafterWirelessTermMenu",
                 "net.pedroksl.advanced_ae.client.gui.QuantumCrafterTermScreen",
                 "net.pedroksl.advanced_ae.client.gui.QuantumCrafterWirelessTermScreen" -> SEARCH_ROW;
            case "net.pedroksl.advanced_ae.gui.AdvPatternEncoderMenu",
                 "net.pedroksl.advanced_ae.gui.patternencoder.AdvPatternEncoderMenu",
                 "net.pedroksl.advanced_ae.client.gui.AdvPatternEncoderScreen" -> ENCODER_CONTROLS;
            default -> 0;
        };
    }

    static boolean catalog(Object screen) {
        return inset(screen) == SEARCH_ROW;
    }

    static int rows(int height) {
        // Leave the desktop bevel below the last complete row. The native
        // getMaxRows measures a full screen including a player inventory.
        return Math.max(2, (height - CATALOG_HEADER - 4) / ROW_HEIGHT);
    }
}
