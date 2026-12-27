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
    static void verifyInventory(Path output, boolean hidden) {
        try {
            int chest = ownerPixels(output, "jade-chest");
            int off = ownerPixels(output, "jade-off");
            int first = ownerPixels(output, "jade-inventory");
            int switched = ownerPixels(output, "jade-inventory-switched");
            if (chest < 150 || off != 0 || (hidden ? first : switched) != 0
                    || (hidden ? switched : first) < chest * 3 / 4)
                throw new IllegalStateException("Jade owner glyph counts chest/off/first/switched "
                        + chest + "/" + off + "/" + first + "/" + switched + " hidden=" + hidden);
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot inspect the Jade inventory frames", failure);
        }
    }

    private static int ownerPixels(Path output, String name) throws IOException {
        var image = javax.imageio.ImageIO.read(output.resolve("screenshots").resolve(name + ".png").toFile());
        int count = 0;
        for (int y = 0; y < 125; y++) {
            for (int x = image.getWidth() / 2 - 140; x < image.getWidth() / 2 + 140; x++) {
                int rgb = image.getRGB(x, y);
                if ((rgb & 0xff) > 215 && (rgb >> 8 & 0xff) < 100 && (rgb >> 16 & 0xff) < 100) count++;
            }
        }
        return count;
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
