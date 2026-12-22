package org.siu.reference;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;

final class Client extends ModernGame {
    static Screen screen(Minecraft mc) { return mc.screen; }
    static void screen(Minecraft mc, Screen screen) { mc.setScreen(screen); }
    static boolean overlay(Minecraft mc) { return mc.getOverlay() != null; }
    static void clearToasts(Minecraft mc) { mc.getToastManager().clear(); }
    static void capture(Minecraft mc, Consumer<NativeImage> save) {
        Screenshot.takeScreenshot(mc.getMainRenderTarget(), save);
    }
}
