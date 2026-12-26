package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;

/** Read the query owned by the publisher's widget on both the original and detached screens. */
public final class RechiseledFixture {
    public static final String QUERY = "stone bricks";

    private RechiseledFixture() {}

    public static String search() {
        try {
            var field = Class.forName("com.supermartijn642.rechiseled.screen.BaseChiselingContainerScreen")
                    .getDeclaredField("searchText");
            field.setAccessible(true);
            return (String) field.get(null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Rechiseled search", error);
        }
    }

    public static void clear(Screen screen, String query, boolean classic) {
        CreativeInput.tap(screen, InputConstants.KEY_END, classic);
        for (int i = 0; i < query.length(); i++) CreativeInput.tap(screen, InputConstants.KEY_BACKSPACE, classic);
    }
}
