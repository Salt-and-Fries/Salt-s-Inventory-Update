package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Query Colorwheel in ATM10 without changing its alert setting or loading a shader. */
public final class PackChat {
    private static final String QUERY = "/colorwheel alertIncompatiblePack";

    private PackChat() {}

    public static void open(Minecraft mc) {
        try {
            HostedInput.press(mc.options.keyChat);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot press the configured chat key", failure);
        }
    }

    public static boolean ready(Object screen, boolean typed) {
        return screen instanceof Screen chat
                && chat.getClass().getName().equals("net.minecraft.client.gui.screens.ChatScreen")
                && chat.getFocused() instanceof EditBox box && box.isFocused()
                && box.getValue().equals(typed ? QUERY : "");
    }

    public static void type(Object screen) {
        if (!ready(screen, false)) throw new IllegalStateException("Expected the empty chat field");
        CreativeInput.type((Screen) screen, QUERY, true);
    }

    public static void submit(Object screen) {
        if (!ready(screen, true)) throw new IllegalStateException("Unexpected chat contents");
        CreativeInput.tap((Screen) screen, 257, true);
    }
}
