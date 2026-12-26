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
    public static final String FLAG = "ad_astra:white_flag";
    public static final String CAN = "ad_astra_giselle_addon:oxygen_can";
    private static final String OXYGEN = "ad_astra_giselle_addon.common.content.oxygen.";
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

    public static void flag(ServerPlayer player, ServerLevel level, BlockPos pos, Block flag) {
        level.removeBlock(pos, false);
        level.setBlockAndUpdate(pos, flag.defaultBlockState());
        flag.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(flag.asItem()));
    }

    public static boolean blankFlag(Object screen) {
        if (screen == null || !(ROOT + "client.screens.blocks.FlagUrlScreen").equals(screen.getClass().getName()))
            return false;
        try {
            var field = screen.getClass().getDeclaredField("urlField");
            var button = screen.getClass().getDeclaredField("button");
            field.setAccessible(true);
            button.setAccessible(true);
            return ((net.minecraft.client.gui.components.EditBox) field.get(screen)).getValue().isEmpty()
                    && !((net.minecraft.client.gui.components.Button) button.get(screen)).active;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing flag URL controls", failure);
        }
    }

    public static void holdCan(ServerPlayer player, Item can) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(can));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean charging(net.minecraft.world.entity.player.Player player, String version) {
        var stack = player.getMainHandItem();
        if (stack.isEmpty() || !suited(player)) return false;
        try {
            // The publisher accepts a Botarium holder in 1.20 and a Common
            // Storage Lib slot context in 1.21. Observe the ordinary hand stack.
            var lookup = java.util.Arrays.stream(Class.forName(OXYGEN + "OxygenChargerUtils").getMethods())
                    .filter(method -> method.getName().equals("get") && method.getParameterCount() == 1)
                    .findFirst().orElseThrow();
            var type = lookup.getParameterTypes()[0];
            var slot = version.equals("1.20.1") ? type.getConstructor(ItemStack.class).newInstance(stack)
                    : type.getMethod("ofIsolated", ItemStack.class).invoke(null, stack);
            var charger = lookup.invoke(null, slot);
            return charger != null && ((Enum<?>) Class.forName(OXYGEN + "IOxygenCharger")
                    .getMethod("getChargeMode").invoke(charger)).name().equals("ARMORS");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing oxygen can state", failure);
        }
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
