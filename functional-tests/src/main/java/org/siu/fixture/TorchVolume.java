package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Ordinary use opens a standalone range editor on 1.21.1. Forge 20.1.9 sends the overlay directly. */
public enum TorchVolume {
    TORCH("megatorch"), LAMP("dreadlamp");

    public final String block, prefix;
    private static final String CLIENT = "net.xalcon.torchmaster.client.";
    private static final int DEFAULT_FORGE_COLOR = 10551072;

    TorchVolume(String path) {
        block = "torchmaster:" + path;
        prefix = "torch-" + path + "-";
    }

    public void place(ServerLevel level, ServerPlayer user, BlockPos pos, Function<String, Block> blocks) {
        user.getInventory().clearContent();
        user.inventoryMenu.broadcastFullState();
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        var light = blocks.apply(block);
        level.setBlock(pos, light.defaultBlockState(), 3);
        light.setPlacedBy(level, pos, level.getBlockState(pos), user, new ItemStack(light.asItem()));
    }

    public boolean placed(Minecraft mc, BlockPos pos, Block light) {
        return mc.level.getBlockState(pos).is(light) && mc.player.getMainHandItem().isEmpty();
    }

    public static void dye(ServerPlayer player, Item dye) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(dye));
        player.inventoryMenu.broadcastFullState();
    }

    public static void clear(ServerPlayer player, Item dye) {
        if (!player.getMainHandItem().is(dye) || player.getMainHandItem().getCount() != 1)
            throw new IllegalStateException("Range display consumed dye");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }

    public enum Action {
        OPEN, ENABLE, COLOR, VOLUME, REOPEN, DISABLE, DONE, SHOW, TINT, SNEAK, HIDE, STAND;

        public static List<Action> steps(boolean forge) {
            return forge ? List.of(SHOW, TINT, SNEAK, HIDE, STAND)
                    : List.of(OPEN, ENABLE, COLOR, VOLUME, REOPEN, DISABLE, DONE);
        }

        public String label(TorchVolume light) { return light.prefix + name().toLowerCase(java.util.Locale.ROOT); }
        public boolean world() { return this == VOLUME || this == SHOW || this == TINT || this == HIDE; }
        public boolean frame() { return this != DONE && this != SNEAK && this != STAND; }

        public void start(Minecraft mc, Screen screen, BlockPos pos, String version) {
            switch (this) {
                case OPEN, REOPEN, SHOW, TINT, HIDE -> {
                    HostedInput.aim(mc, Vec3.atCenterOf(pos));
                    mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.outlineHit(mc, pos));
                }
                case SNEAK, STAND -> mc.options.keyShift.setDown(this == SNEAK);
                case ENABLE, COLOR, DISABLE, VOLUME -> HostedInput.click(screen, version,
                        screen.width / 2 + (this == COLOR ? 110 : 0), screen.height / 2 + (this == VOLUME ? 47 : 5));
                case DONE -> CreativeInput.tap(screen, com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE, true);
            }
        }

        public boolean ready(Minecraft mc, Screen screen, BlockPos pos) {
            if (mc.player.containerMenu != mc.player.inventoryMenu) return false;
            if (this == SNEAK || this == STAND) return screen == null && mc.player.isCrouching() == (this == SNEAK);
            if (world() || this == DONE) return screen == null && overlay(mc, pos, null);
            return screen != null && screen.getClass().getName().equals(CLIENT + "gui.EntityBlockingLightSettingsScreen")
                    && overlay(mc, pos, screen);
        }

        public boolean showingOverInventory(Minecraft mc, BlockPos pos) {
            return (this == VOLUME || this == SHOW) && mc.player.containerMenu == mc.player.inventoryMenu
                    && overlay(mc, pos, null);
        }

        private boolean overlay(Minecraft mc, BlockPos pos, Screen screen) {
            try {
                if (this == SHOW || this == TINT || this == HIDE) return forgeOverlay(pos);
                boolean editor = screen != null;
                Object info = Class.forName(CLIENT + "VolumeRendererOverlay")
                        .getMethod("getLightOverlay", ResourceKey.class, Vec3i.class).invoke(null, mc.level.dimension(), pos);
                boolean on = this == ENABLE || this == COLOR || this == VOLUME || this == REOPEN;
                if (editor && (!pos.equals(field(screen, "torchPos")) || (boolean) field(screen, "overlayOn") != on)) return false;
                if (!on) return info == null;
                int color = this == ENABLE ? 0 : 1;
                return info != null && (int) field(info, "colorIndex") == color && (int) field(info, "range") > 0
                        && (!editor || field(info, "range").equals(field(screen, "range")))
                        && (boolean) field(info, "showVolume") && (boolean) field(info, "showLocation");
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect Torchmaster range display", error);
            }
        }

        private boolean forgeOverlay(BlockPos pos) throws ReflectiveOperationException {
            Class<?> renderer = Class.forName(CLIENT + "EntityBlockingVolumeRenderer");
            Object volume = ((Map<?, ?>) field(renderer, "volumeLights")).get(pos);
            Object color = ((Map<?, ?>) field(renderer, "locationLights")).get(pos);
            if (this == HIDE) return volume == null && color == null;
            return volume != null && color instanceof Integer rgb && (rgb == DEFAULT_FORGE_COLOR) == (this == SHOW);
        }

        private static Object field(Object owner, String name) throws ReflectiveOperationException {
            Class<?> type = owner instanceof Class<?> outer ? outer : owner.getClass();
            var field = type.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        }
    }
}
