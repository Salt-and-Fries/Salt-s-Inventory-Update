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
        if (item.equals(BOW)) swing(mc);
        else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    private static void swing(Minecraft mc) {
        try {
            var player = net.minecraft.world.entity.LivingEntity.class;
            try {
                player.getMethod("swing", InteractionHand.class).invoke(mc.player, InteractionHand.MAIN_HAND);
            } catch (NoSuchMethodException newAnimation) {
                // Minecraft 26.3 uses the held stack's animation for a normal local attack.
                var stack = mc.player.getMainHandItem();
                var attack = stack.getClass().getMethod("getAttackAnimation");
                player.getMethod("swing", InteractionHand.class, attack.getReturnType(), boolean.class)
                    .invoke(mc.player, InteractionHand.MAIN_HAND, attack.invoke(stack), true);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Vigor Bow swing unavailable", failure);
        }
    }

    public static String menu(String item, String version) {
        return item + (version.equals("1.20.1") ? "_container" : "");
    }

    public static int slots(String item) {
        return item.equals("bhc:soul_heart_amulet") ? 5 : 4;
    }
}
