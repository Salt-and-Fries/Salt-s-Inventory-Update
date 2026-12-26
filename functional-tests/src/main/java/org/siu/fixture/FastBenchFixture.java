package org.siu.fixture;

import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;

/** Test the live flag in memory without editing the player's config or inventing a replacement widget. */
public final class FastBenchFixture {
    private FastBenchFixture() {}

    public static boolean hidden() {
        try {
            return Class.forName("dev.shadowsoffire.fastbench.FastBench").getField("removeBookButton").getBoolean(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    public static void hide(boolean value) {
        try {
            Class.forName("dev.shadowsoffire.fastbench.FastBench").getField("removeBookButton").setBoolean(null, value);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    /** The isolated profile uses the vanilla green book on a neutral panel. A dead button can still be drawn. */
    public static int greenPixels(Path capture, int x, int y, int guiWidth) {
        try {
            var image = ImageIO.read(capture.toFile());
            double scale = image.getWidth() / (double) guiWidth;
            int count = 0;
            for (int v = 2; v < 16; v++) {
                for (int u = 2; u < 18; u++) {
                    int rgb = image.getRGB((int) ((x + u + 0.5) * scale), (int) ((y + v + 0.5) * scale));
                    int green = (rgb >> 8) & 255;
                    if (green > Math.max((rgb >> 16) & 255, rgb & 255) + 20) count++;
                }
            }
            return count;
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read " + capture, failure);
        }
    }

    public static void assertNativeButton(Screen screen, boolean visible) {
        try {
            var matcher = Class.forName("dev.shadowsoffire.fastbench.ClientHandler")
                .getDeclaredMethod("isBookButton", ImageButton.class);
            matcher.setAccessible(true);
            int found = 0;
            for (var child : screen.children()) {
                if (child instanceof ImageButton button && Boolean.TRUE.equals(matcher.invoke(null, button))) {
                    if (button.visible != visible) throw new IllegalStateException("Unexpected native visibility " + screen);
                    found++;
                }
            }
            if (found != 1) throw new IllegalStateException("Expected one native recipe widget on " + screen + ", got " + found);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
