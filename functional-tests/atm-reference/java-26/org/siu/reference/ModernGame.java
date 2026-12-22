package org.siu.reference;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

abstract class ModernGame {
    static ServerLevel level(ServerPlayer player) { return player.level(); }
    static Block block(String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id)); }

    static void createWorld(Minecraft mc) {
        mc.resizeGui();
        var settings = new LevelSettings("SIU disposable QA", GameType.SURVIVAL,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("native-reference", settings, new WorldOptions(424242L, false, false),
                access -> access.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                        .value().createWorldDimensions(), null);
    }

    static void click(AbstractContainerScreen<?> screen, Slot slot) {
        click(screen, slot.x + 8, slot.y + 8);
    }

    static void click(AbstractContainerScreen<?> screen, int localX, int localY) {
        double x = screen.getLeftPos() + localX;
        double y = screen.getTopPos() + localY;
        var event = new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
        screen.mouseMoved(x, y);
        screen.mouseClicked(event, false);
        screen.mouseReleased(event);
    }

    static void hover(Minecraft mc, AbstractContainerScreen<?> screen, int localX, int localY) {
        var window = mc.getWindow();
        org.lwjgl.glfw.GLFW.glfwSetCursorPos(window.handle(),
                (screen.getLeftPos() + localX) * window.getGuiScale(),
                (screen.getTopPos() + localY) * window.getGuiScale());
    }
}
