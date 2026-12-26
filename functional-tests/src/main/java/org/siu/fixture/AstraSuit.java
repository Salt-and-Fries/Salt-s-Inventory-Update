package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Native oxygen gauge and radio, with no selection or playback of a station. */
public final class AstraSuit {
    public static final String SUIT = "ad_astra:space_suit";
    public static final String RADIO = "ad_astra:radio";
    private static final String ROOT = "earth.terrarium.adastra.";
    private static final String SCREEN = ROOT + "client.radio.screen.RadioScreen";

    private AstraSuit() {}

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, Block radio, Function<String, Item> items) {
        player.getInventory().clearContent();
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(items.apply("ad_astra:space_helmet")));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(items.apply(SUIT)));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(items.apply("ad_astra:space_pants")));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(items.apply("ad_astra:space_boots")));
        player.inventoryMenu.broadcastFullState();
        if (!suited(player)) throw new IllegalStateException("Ad Astra does not recognize the suit");
        level.setBlockAndUpdate(pos, radio.defaultBlockState());
    }

    public static boolean suited(LivingEntity player) {
        try {
            return (boolean) Class.forName(ROOT + "common.items.armor.SpaceSuitItem")
                    .getMethod("hasFullSet", LivingEntity.class).invoke(null, player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing suit API", failure);
        }
    }

    public static void open(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public static boolean radio(Object screen, int volume) {
        if (screen == null || !SCREEN.equals(screen.getClass().getName())) return false;
        try {
            return Class.forName(ROOT + "client.config.RadioConfig").getField("volume").getInt(null) == volume
                    && Class.forName(ROOT + "client.radio.audio.RadioHandler").getMethod("getLastStation").invoke(null) == null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing radio settings", failure);
        }
    }

    public static void volume(Screen screen, boolean increase) {
        double x = (screen.width - 253) / 2 + 126;
        double y = (screen.height - 138) / 2 + (increase ? 93 : 115);
        screen.mouseMoved(x, y);
        try {
            for (String method : new String[]{"mouseClicked", "mouseReleased"})
                Screen.class.getMethod(method, double.class, double.class, int.class).invoke(screen, x, y, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing radio volume control", failure);
        }
    }
}
