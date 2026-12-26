package org.siu.reference;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** 1.21.11 has the newer input events and the earlier NeoForge container coordinates. */
final class Client {
    static void resize(Minecraft mc) { mc.resizeDisplay(); }
    static Screen screen(Minecraft mc) { return mc.screen; }
    static void screen(Minecraft mc, Screen screen) { mc.setScreen(screen); }
    static boolean overlay(Minecraft mc) { return mc.getOverlay() != null; }
    static void clearToasts(Minecraft mc) { mc.getToastManager().clear(); }
    static ServerLevel level(ServerPlayer player) { return player.level(); }
    static Block block(String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id)); }
    static Item item(String id) { return BuiltInRegistries.ITEM.getValue(Identifier.parse(id)); }

    static void createWorld(Minecraft mc) {
        mc.resizeDisplay();
        var configuration = WorldDataConfiguration.DEFAULT;
        var settings = new LevelSettings("SIU disposable QA", GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                true, new GameRules(configuration.enabledFeatures()), configuration);
        mc.createWorldOpenFlows().createFreshLevel("native-reference", settings, new WorldOptions(424242L, false, false),
                access -> access.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                        .value().createWorldDimensions(), null);
    }

    static void click(AbstractContainerScreen<?> screen, Slot slot) {
        click(screen, slot.x + 8, slot.y + 8);
    }

    static void click(AbstractContainerScreen<?> screen, int localX, int localY) {
        click(screen, localX, localY, 0);
    }

    static void interact(Minecraft mc, Entity entity) {
        mc.gameMode.interact(mc.player, entity, InteractionHand.MAIN_HAND);
    }

    static void escape(AbstractContainerScreen<?> screen) {
        screen.keyPressed(new KeyEvent(256, 0, 0));
    }

    static void click(AbstractContainerScreen<?> screen, int localX, int localY, int button) {
        clickAbsolute(screen, (int) NativeReference.screenField(screen, "leftPos") + localX,
                (int) NativeReference.screenField(screen, "topPos") + localY, button);
    }

    static void clickAbsolute(net.minecraft.client.gui.screens.Screen screen, double x, double y) {
        clickAbsolute(screen, x, y, 0);
    }

    private static void clickAbsolute(net.minecraft.client.gui.screens.Screen screen, double x, double y, int button) {
        var event = new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0));
        screen.mouseMoved(x, y);
        screen.mouseClicked(event, false);
        screen.mouseReleased(event);
    }

    static void hover(Minecraft mc, AbstractContainerScreen<?> screen, int localX, int localY) {
        NativeReference.pointer(mc, screen, (int) NativeReference.screenField(screen, "leftPos") + localX,
                (int) NativeReference.screenField(screen, "topPos") + localY);
    }

    static void capture(Minecraft mc, Consumer<NativeImage> save) {
        Screenshot.takeScreenshot(mc.getMainRenderTarget(), save);
    }
}
