package org.siu.fixture;

import java.util.List;

/** Use the same publisher paths for the placed machines and held items in both packs. */
public final class DireFixture {
    public static final String MOD = "justdirethings:";
    public static final String TOOL = MOD + "ferricore_pickaxe";
    public static final List<String> BLOCKS = List.of("blockbreakert1", "blockbreakert2", "blockplacert1", "blockplacert2",
            "blockswappert1", "blockswappert2", "clickert1", "clickert2", "droppert1", "droppert2", "energytransmitter",
            "experienceholder", "fluidcollectort1", "fluidcollectort2", "fluidplacert1", "fluidplacert2", "generatort1",
            "generatorfluidt1", "inventory_holder", "itemcollector", "paradoxmachine", "playeraccessor", "sensort1", "sensort2");

    private DireFixture() {}

    public static String menu(String label) {
        var key = label.substring("dire-".length());
        return MOD + switch (key) {
            case "itemcollector" -> "item_collector_container";
            case "fuelcanister", "pocketgenerator" -> key;
            case "toolsetting" -> "tool_settings";
            default -> key + "_container";
        };
    }
}
