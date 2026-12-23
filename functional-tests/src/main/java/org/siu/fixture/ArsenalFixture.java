package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Use both publisher UI styles and unlock the drawer with the actual Forge Key. */
public final class ArsenalFixture {
    private static final String ROOT = "com.titammods.hephaestus_tools.";
    public static final String KEY = "hephaestus_tools:forge_key";
    public static final String STORAGE = "ht-storage";
    public static final String MODERN = "ht-modern";

    private ArsenalFixture() {}

    public static void chooseStyle(boolean modern) {
        try {
            var config = Class.forName(ROOT + "config.HephaestusConfig");
            config.getMethod("setModernInterface", boolean.class).invoke(null, modern);
            if ((boolean) config.getMethod("modernInterface").invoke(null) != modern)
                throw new IllegalStateException("Arsenal style was not saved");
            Class.forName(ROOT + "client.TableStyleClient").getMethod("send").invoke(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to select the arsenal interface", failure);
        }
    }

    public static void unlock(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public static boolean unlocked(Minecraft mc, BlockPos pos) {
        return mc.level.getBlockState(pos).getValue(BlockStateProperties.OPEN);
    }
}
