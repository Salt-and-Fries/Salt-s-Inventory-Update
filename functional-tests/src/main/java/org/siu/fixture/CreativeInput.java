package org.siu.fixture;

import net.minecraft.client.gui.screens.Screen;

/** Drive the actual focused edit box on both sides of the character-event API change. */
public final class CreativeInput {
    private CreativeInput() {}
    public static void type(Screen screen, String text, boolean classic) {
        try {
            if (classic) {
                var typed = screen.getClass().getMethod("charTyped", char.class, int.class);
                for (char ch : text.toCharArray()) typed.invoke(screen, ch, 0);
            } else {
                var type = Class.forName("net.minecraft.client.input.CharacterEvent");
                var event = type.getConstructor(int.class);
                var typed = screen.getClass().getMethod("charTyped", type);
                for (char ch : text.toCharArray()) typed.invoke(screen, event.newInstance((int) ch));
            }
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }
}
