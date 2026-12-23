package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

/** BHC amulets use right click, the blade uses sneak-use and the bow uses a sneaking swing. */
public final class HeartFixture {
    public static final String INSERT = "bhc:red_heart_canister";
    private static final String BOW = "bhc:vigor_bow";

    private HeartFixture() {}

    public static boolean sneak(String item) {
        return item.equals(BOW) || item.equals("bhc:blade_of_vitality");
    }

    public static void open(Minecraft mc, String item) {
        if (item.equals(BOW)) mc.player.swing(InteractionHand.MAIN_HAND);
        else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    public static String menu(String item, String version) {
        return item + (version.equals("1.20.1") ? "_container" : "");
    }

    public static int slots(String item) {
        return item.equals("bhc:soul_heart_amulet") ? 5 : 4;
    }
}
