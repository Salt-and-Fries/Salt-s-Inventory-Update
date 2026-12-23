package org.siu.fixture;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Drive the actual focused edit box on both sides of the character-event API change. */
public final class CreativeInput {
    private CreativeInput() {}

    // Resolve input on the base class. Looking up a method on a mod screen
    // can link unrelated optional parameter types such as Mekanism chemicals.
    // Invocation still dispatches to the concrete screen's override.
    public static void key(Screen screen, int key, boolean classic) throws ReflectiveOperationException {
        if (classic) Screen.class.getMethod("keyPressed", int.class, int.class, int.class).invoke(screen, key, 0, 0);
        else {
            var type = Class.forName("net.minecraft.client.input.KeyEvent");
            var event = type.getConstructor(int.class, int.class, int.class).newInstance(key, 0, 0);
            Screen.class.getMethod("keyPressed", type).invoke(screen, event);
        }
    }

    public static void replace(Screen screen, EditBox field, String number, boolean classic) throws ReflectiveOperationException {
        int length = field.getValue().length();
        key(screen, 269, classic); // End
        for (int i = 0; i < length; ++i) key(screen, 259, classic); // Backspace
        type(screen, number, classic);
        if (!field.getValue().equals(number)) throw new IllegalStateException("Text field retained " + field.getValue());
    }

    public static void type(Screen screen, String text, boolean classic) {
        try {
            if (classic) {
                var typed = Screen.class.getMethod("charTyped", char.class, int.class);
                for (char ch : text.toCharArray()) typed.invoke(screen, ch, 0);
            } else {
                var type = Class.forName("net.minecraft.client.input.CharacterEvent");
                var typed = Screen.class.getMethod("charTyped", type);
                // 1.21.11 carries both the code point and keyboard modifiers.
                // The 26.x input record carries only the code point.
                try {
                    var event = type.getConstructor(int.class, int.class);
                    for (int ch : text.codePoints().toArray()) typed.invoke(screen, event.newInstance(ch, 0));
                } catch (NoSuchMethodException singleArgument) {
                    var event = type.getConstructor(int.class);
                    for (int ch : text.codePoints().toArray()) typed.invoke(screen, event.newInstance(ch));
                }
            }
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }
}
