package org.siu.reference;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

abstract class ClassicGame {
    static void resize(Minecraft mc) { mc.resizeDisplay(); }
    static Screen screen(Minecraft mc) { return mc.screen; }
    static void screen(Minecraft mc, Screen screen) { mc.setScreen(screen); }
    static boolean overlay(Minecraft mc) { return mc.getOverlay() != null; }
    static void clearToasts(Minecraft mc) { mc.getToasts().clear(); }
    static ServerLevel level(ServerPlayer player) { return player.serverLevel(); }
    static Block block(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.tryParse(id)); }
    static Item item(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id)); }

    static void click(AbstractContainerScreen<?> screen, Slot slot) {
        click(screen, slot.x + 8, slot.y + 8);
    }

    static void click(AbstractContainerScreen<?> screen, int localX, int localY) {
        click(screen, localX, localY, 0);
    }

    static void interact(Minecraft mc, net.minecraft.world.entity.Entity entity) {
        mc.gameMode.interact(mc.player, entity, net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    static void escape(AbstractContainerScreen<?> screen) {
        screen.keyPressed(256, 0, 0);
    }

    static void click(AbstractContainerScreen<?> screen, int localX, int localY, int button) {
        clickAbsolute(screen, (int) NativeReference.screenField(screen, "leftPos") + localX,
                (int) NativeReference.screenField(screen, "topPos") + localY, button);
    }

    static void clickAbsolute(net.minecraft.client.gui.screens.Screen screen, double x, double y) {
        clickAbsolute(screen, x, y, 0);
    }

    private static void clickAbsolute(net.minecraft.client.gui.screens.Screen screen, double x, double y, int button) {
        screen.mouseMoved(x, y);
        screen.mouseClicked(x, y, button);
        screen.mouseReleased(x, y, button);
    }

    static void hover(Minecraft mc, AbstractContainerScreen<?> screen, int localX, int localY) {
        NativeReference.pointer(mc, screen, (int) NativeReference.screenField(screen, "leftPos") + localX,
                (int) NativeReference.screenField(screen, "topPos") + localY);
    }

    static void capture(Minecraft mc, Consumer<NativeImage> save) {
        save.accept(Screenshot.takeScreenshot(mc.getMainRenderTarget()));
    }
}
