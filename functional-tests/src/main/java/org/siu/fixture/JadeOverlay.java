package org.siu.fixture;

import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/** Observes the actual Jade HUD, including the icon selected by its registered providers. */
public final class JadeOverlay {
    private JadeOverlay() {}

    public static boolean shown() {
        try {
            return Class.forName("snownee.jade.overlay.OverlayRenderer").getField("shown").getBoolean(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Jade's overlay", failure);
        }
    }

    static boolean hideFromScreens(Boolean change) {
        try {
            var settings = TooltipFixture.jadeSettings();
            if (change != null)
                settings.getClass().getMethod("setHideFromGUIs", boolean.class).invoke(settings, change);
            boolean hidden = (boolean) settings.getClass().getMethod("shouldHideFromGUIs").invoke(settings);
            if (change != null && hidden != change)
                throw new IllegalStateException("Jade did not apply its GUI visibility setting");
            return hidden;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Jade GUI visibility setting", failure);
        }
    }

    static boolean visibleWith(Screen screen, boolean modern) {
        // NeoForge skips the render event entirely while a GUI hides Jade.
        // OverlayRenderer.shown then describes the last world frame.
        try {
            var proxy = Class.forName("snownee.jade.util.ClientProxy");
            var policy = proxy.getMethod(modern ? "shouldHideWithGui" : "shouldShowWithGui",
                    Minecraft.class, Screen.class);
            return modern != (boolean) policy.invoke(null, Minecraft.getInstance(), screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Jade's screen visibility policy", failure);
        }
    }

    /** Check the actual blue owner glyphs above the open inventory against both world controls. */
    static void verifyInventory(Path output, boolean hidden, boolean vanilla) {
        try {
            var root = output.resolve("screenshots");
            var world = javax.imageio.ImageIO.read(root.resolve("jade-chest.png").toFile());
            var disabled = javax.imageio.ImageIO.read(root.resolve("jade-off.png").toFile());
            var before = javax.imageio.ImageIO.read(root.resolve("jade-inventory.png").toFile());
            var after = javax.imageio.ImageIO.read(root.resolve("jade-inventory-switched.png").toFile());
            int chest = 0, off = 0, first = 0, switched = 0;
            for (int y = 0; y < 125; y++) {
                for (int x = world.getWidth() / 2 - 140; x < world.getWidth() / 2 + 140; x++) {
                    if (!ownerGlyph(world.getRGB(x, y), false)) continue;
                    chest++;
                    if (ownerGlyph(disabled.getRGB(x, y), false)) off++;
                    if (ownerGlyph(before.getRGB(x, y), vanilla)) first++;
                    if (ownerGlyph(after.getRGB(x, y), vanilla)) switched++;
                }
            }
            if (chest < 150 || off != 0 || (hidden ? first : switched) != 0
                    || (hidden ? switched : first) < chest * 3 / 4)
                throw new IllegalStateException("Jade owner glyph counts chest/off/first/switched "
                        + chest + "/" + off + "/" + first + "/" + switched + " hidden=" + hidden);
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot inspect the Jade inventory frames", failure);
        }
    }

    static void verifyPad(Path output) {
        int crafted = warningPixels(output.resolve("screenshots/pad-crafted.png"));
        int generated = warningPixels(output.resolve("screenshots/pad-generated.png"));
        if (generated < crafted + 150)
            throw new IllegalStateException("Jade no-drop warning missing. Red pixels " + crafted + " to " + generated);
    }

    private static int warningPixels(Path path) {
        try {
            var image = javax.imageio.ImageIO.read(path.toFile());
            int pixels = 0;
            for (int y = 0; y < 150; y++) {
                for (int x = image.getWidth() / 2 - 210; x < image.getWidth() / 2 + 210; x++) {
                    int rgb = image.getRGB(x, y);
                    if ((rgb >> 16 & 255) > 220 && (rgb >> 8 & 255) < 110 && (rgb & 255) < 110) pixels++;
                }
            }
            return pixels;
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot inspect " + path, failure);
        }
    }

    private static boolean ownerGlyph(int rgb, boolean vanilla) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        // The native inventory draws a dark backdrop above Jade. Its 416 foreground
        // pixels are (32,32,73) or (33,33,74) instead of the world's (84,84,252).
        return vanilla ? r < 45 && Math.abs(r - g) <= 3 && b >= 65 && b <= 95 && b >= 2 * Math.max(r, g)
                : r < 100 && g < 100 && b > 215;
    }

    static ItemStack icon(boolean modern) {
        try {
            Object handler = modern
                    ? Class.forName("snownee.jade.JadeClient").getMethod("tickHandler").invoke(null)
                    : Class.forName("snownee.jade.overlay.WailaTickHandler").getMethod("instance").invoke(null);
            var box = handler.getClass().getField("rootElement").get(handler);
            if (box == null) return ItemStack.EMPTY;
            var icon = box.getClass().getMethod("getIcon").invoke(box);
            if (icon == null) return ItemStack.EMPTY;
            return (ItemStack) icon.getClass().getMethod("getItem").invoke(icon);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Jade's displayed item", failure);
        }
    }
}
