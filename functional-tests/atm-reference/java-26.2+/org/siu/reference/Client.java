package org.siu.reference;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;

final class Client extends ModernGame {
    static Screen screen(Minecraft mc) { return mc.gui.screen(); }
    static void screen(Minecraft mc, Screen screen) { mc.gui.setScreen(screen); }
    static boolean overlay(Minecraft mc) { return mc.gui.overlay() != null; }
    static void clearToasts(Minecraft mc) { mc.gui.toastManager().clear(); }
    static void capture(Minecraft mc, Consumer<NativeImage> save) {
        Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), save);
    }
}
