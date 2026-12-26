package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Inspect the original inventory, shared by the vanilla and SIU capture clients. */
public final class DarkModeFixture {
    private DarkModeFixture() {}

    public static Button original(List<?> children, String minecraft) {
        var label = Component.translatable("gui.darkmodeeverywhere.dark_mode").getString();
        var buttons = children.stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(button -> button.getMessage().getString().equals(label)).toList();
        // Forge 1.2.4 subscribes to ScreenEvent.Init itself, receiving Pre and Post.
        // Only the upstream inventory has two listeners at the same position.
        int expected = minecraft.equals("1.20.1") ? 2 : 1;
        if (buttons.size() != expected)
            throw new IllegalStateException("Expected " + expected + " Dark Mode listeners, got " + buttons.size());
        Button first = buttons.get(0);
        for (var button : buttons) {
            if (!button.active || !button.visible || button.getWidth() != 60 || button.getHeight() != 20
                    || button.getX() != first.getX() || button.getY() != first.getY())
                throw new IllegalStateException("Expected one active 60x20 Dark Mode hit area");
        }
        return first;
    }
}
