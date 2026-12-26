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
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.siu.fixture.ForbiddenFixture;

abstract class ModernGame {
    static void resize(Minecraft mc) { mc.resizeGui(); }
    static ServerLevel level(ServerPlayer player) { return player.level(); }
    static Block block(String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id)); }
    static Item item(String id) { return BuiltInRegistries.ITEM.getValue(Identifier.parse(id)); }

    static void createWorld(Minecraft mc) {
        mc.resizeGui();
        var config = "fapreview".equals(System.getenv("ATM_REFERENCE_SCENARIO"))
                ? ForbiddenFixture.preview(block(ForbiddenFixture.WAND)) : WorldDataConfiguration.DEFAULT;
        var settings = new LevelSettings("SIU disposable QA", GameType.SURVIVAL,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, config);
        mc.createWorldOpenFlows().createFreshLevel("native-reference", settings, new WorldOptions(424242L, false, false),
                access -> access.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                        .value().createWorldDimensions(), null);
    }

    static void click(AbstractContainerScreen<?> screen, Slot slot) {
        click(screen, slot.x + 8, slot.y + 8);
    }

    static void click(AbstractContainerScreen<?> screen, int localX, int localY) {
        double x = (int) NativeReference.screenField(screen, "leftPos") + localX;
        double y = (int) NativeReference.screenField(screen, "topPos") + localY;
        clickAbsolute(screen, x, y);
    }

    static void interact(Minecraft mc, net.minecraft.world.entity.Entity entity) {
        mc.gameMode.interact(mc.player, entity, new net.minecraft.world.phys.EntityHitResult(entity),
                net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    static void escape(AbstractContainerScreen<?> screen) {
        screen.keyPressed(new net.minecraft.client.input.KeyEvent(InputConstants.KEY_ESCAPE, 0, 0));
    }

    static void click(AbstractContainerScreen<?> screen, int localX, int localY, int button) {
        clickAbsolute(screen, (int) NativeReference.screenField(screen, "leftPos") + localX,
                (int) NativeReference.screenField(screen, "topPos") + localY, button);
    }

    static void clickAbsolute(net.minecraft.client.gui.screens.Screen screen, double x, double y) {
        clickAbsolute(screen, x, y, InputConstants.MOUSE_BUTTON_LEFT);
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
}
