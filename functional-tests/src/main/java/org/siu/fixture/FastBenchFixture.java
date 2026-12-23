package org.siu.fixture;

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
