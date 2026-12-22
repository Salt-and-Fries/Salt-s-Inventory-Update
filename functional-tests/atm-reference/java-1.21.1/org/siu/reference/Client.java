package org.siu.reference;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

final class Client {
    static Screen screen(Minecraft mc) { return mc.screen; }
    static void screen(Minecraft mc, Screen screen) { mc.setScreen(screen); }
    static boolean overlay(Minecraft mc) { return mc.getOverlay() != null; }
    static void clearToasts(Minecraft mc) { mc.getToasts().clear(); }
    static ServerLevel level(ServerPlayer player) { return player.serverLevel(); }
    static Block block(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)); }
    static Item item(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); }

    static void createWorld(Minecraft mc) {
        mc.resizeDisplay();
        var settings = new LevelSettings("SIU disposable QA", GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                true, new GameRules(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("native-reference", settings, new WorldOptions(424242L, false, false),
                access -> access.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                        .createWorldDimensions(), null);
    }

    static void click(AbstractContainerScreen<?> screen, Slot slot) {
        click(screen, slot.x + 8, slot.y + 8);
    }

    static void click(AbstractContainerScreen<?> screen, int localX, int localY) {
        double x = screen.getGuiLeft() + localX;
        double y = screen.getGuiTop() + localY;
        clickAbsolute(screen, x, y);
    }

    static void interact(Minecraft mc, net.minecraft.world.entity.Entity entity) {
        mc.gameMode.interact(mc.player, entity, net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    static void escape(AbstractContainerScreen<?> screen) {
        screen.keyPressed(256, 0, 0);
    }

    static void clickAbsolute(AbstractContainerScreen<?> screen, double x, double y) {
        screen.mouseMoved(x, y);
        screen.mouseClicked(x, y, 0);
        screen.mouseReleased(x, y, 0);
    }

    static void hover(Minecraft mc, AbstractContainerScreen<?> screen, int localX, int localY) {
        NativeReference.pointer(mc, screen, screen.getGuiLeft() + localX, screen.getGuiTop() + localY);
    }

    static void capture(Minecraft mc, Consumer<NativeImage> save) {
        save.accept(Screenshot.takeScreenshot(mc.getMainRenderTarget()));
    }
}
