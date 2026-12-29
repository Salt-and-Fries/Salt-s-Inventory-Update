package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Drive the actual focused edit box on both sides of the character-event API change. */
public final class CreativeInput {
    private static final int SDL_SCANCODE_RETURN = 40;

    private CreativeInput() {}

    public static boolean classic(String minecraft) {
        return minecraft.equals("1.20.1") || minecraft.equals("1.21.1");
    }

    public static void clickSearch(Screen screen, String version, EditBox field, boolean secondary) {
        HostedInput.click(screen, version, field.getX() + 5, field.getY() + 4,
                secondary ? InputConstants.MOUSE_BUTTON_RIGHT : InputConstants.MOUSE_BUTTON_LEFT);
    }

    /** The final E must reach the focused editor without toggling the inventory. */
    public static void typeCraftingTable(Screen screen, String version) {
        boolean legacy = classic(version);
        type(screen, "crafting tabl", legacy);
        try {
            sendKey(screen, InputConstants.KEY_E, legacy, "keyPressed", 0);
            type(screen, "e", legacy);
            sendKey(screen, InputConstants.KEY_E, legacy, "keyReleased", 0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot send the inventory shortcut during search", e);
        }
    }

    // Resolve input on the base class. Looking up a method on a mod screen
    // can link unrelated optional parameter types such as Mekanism chemicals.
    // Invocation still dispatches to the concrete screen's override.
    public static void key(Screen screen, int key, boolean classic) throws ReflectiveOperationException {
        sendKey(screen, key, classic, "keyPressed", 0);
    }

    public static boolean tap(Screen screen, int key, boolean classic) {
        return tap(screen, key, classic, 0);
    }

    static boolean tap(Screen screen, int key, boolean classic, int modifiers) {
        try {
            boolean handled = sendKey(screen, key, classic, "keyPressed", modifiers);
            sendKey(screen, key, classic, "keyReleased", modifiers);
            return handled;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not send key " + key + " to " + screen, e);
        }
    }

    private static boolean sendKey(Screen screen, int key, boolean classic, String method, int modifiers) throws ReflectiveOperationException {
        if (classic) return (boolean) ObserverNames.method(Screen.class, method, int.class, int.class, int.class).invoke(screen, key, 0, modifiers);
        else {
            var type = Class.forName("net.minecraft.client.input.KeyEvent");
            // 26.3 uses SDL scancodes for bindings but reads the translated keycode for editing.
            // Older versions carry the GLFW key in the first field and an optional scan in the second.
            int code = sdlKeys() ? sdlCode(key) : 0;
            var event = type.getConstructor(int.class, int.class, int.class).newInstance(key, code, modifiers);
            return (boolean) Screen.class.getMethod(method, type).invoke(screen, event);
        }
    }

    static boolean sdlKeys() {
        return InputConstants.KEY_RETURN == SDL_SCANCODE_RETURN;
    }

    static int sdlCode(int scan) throws ReflectiveOperationException {
        return (int) Class.forName("org.lwjgl.sdl.SDLKeyboard")
                .getMethod("SDL_GetKeyFromScancode", int.class, short.class, boolean.class)
                .invoke(null, scan, (short) 0, true);
    }

    public static void replace(Screen screen, EditBox field, String number, boolean classic) throws ReflectiveOperationException {
        int length = field.getValue().length();
        key(screen, InputConstants.KEY_END, classic);
        for (int i = 0; i < length; ++i) key(screen, InputConstants.KEY_BACKSPACE, classic);
        type(screen, number, classic);
        if (!field.getValue().equals(number)) throw new IllegalStateException("Text field retained " + field.getValue());
    }

    public static void type(Screen screen, String text, boolean classic) {
        try {
            if (classic) {
                var typed = ObserverNames.method(Screen.class, "charTyped", char.class, int.class);
                for (char ch : text.toCharArray()) typed.invoke(screen, ch, 0);
            } else {
                var type = Class.forName(ObserverNames.type("net.minecraft.client.input.CharacterEvent"));
                var typed = ObserverNames.method(Screen.class, "charTyped", type);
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
