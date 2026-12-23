package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Item use casts the selected spell. Open the binder through its actual Ars book-key callback. */
public final class ArsFixture {
    private static final String BINDER = "not_enough_glyphs:spell_binder";
    private static final String CURIO = "ars_elemental:curio_bag";
    private static final String CASTER = "ars_elemental:caster_bag";

    private ArsFixture() {}

    public static String menu(String item) {
        return switch (item) {
            case BINDER -> "not_enough_glyphs:spell_holder";
            case CASTER -> "ars_elemental:caster_holder";
            case CURIO -> "ars_elemental:curio_holder";
            default -> throw new IllegalArgumentException(item);
        };
    }

    public static String insert(String item) {
        return switch (item) {
            case BINDER -> "ars_nouveau:spell_parchment";
            case CASTER -> "ars_nouveau:enchanters_shield";
            case CURIO -> "ars_nouveau:dominion_wand";
            default -> throw new IllegalArgumentException(item);
        };
    }

    public static void open(Minecraft mc, String item) {
        if (!BINDER.equals(item)) {
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            return;
        }
        ItemStack stack = mc.player.getMainHandItem();
        try {
            stack.getItem().getClass().getMethod("onOpenBookMenuKeyPressed", ItemStack.class, Player.class)
                .invoke(stack.getItem(), stack, mc.player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open the spell binder", failure);
        }
    }
}
