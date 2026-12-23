package com.salts_inventory_update.compat.titanium;

/** CuttingBoardTile is operated in the world and has no addon menu. */
enum SushiDevice {
    COOLER, BARREL, COOKER, ROLLER;

    private static final String ROOT = "com.buuz135.sushigocrafting.tile.machinery.";

    static SushiDevice find(String provider) {
        return switch (provider) {
            case ROOT + "CoolerBoxTile" -> COOLER;
            case ROOT + "FermentationBarrelTile" -> BARREL;
            case ROOT + "RiceCookerTile" -> COOKER;
            case ROOT + "RollerTile" -> ROLLER;
            default -> null;
        };
    }
}
