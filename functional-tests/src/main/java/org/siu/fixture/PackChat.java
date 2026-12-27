package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Read-only commands submitted through the configured chat key and actual edit field. */
public final class PackChat {
    public final String name;
    public final String mod;
    private final String query;
    private final String version;
    private Object previous;

    public PackChat(String version, boolean wits) {
        this.version = version;
        name = wits ? "wits" : "pack-chat";
        mod = wits ? "wits" : "colorwheel";
        query = wits ? "/wits" : "/colorwheel alertIncompatiblePack";
    }

    public static void open(Minecraft mc) {
        try {
            HostedInput.press(mc.options.keyChat);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot press the configured chat key", failure);
        }
    }

    public boolean ready(Object screen, boolean typed) {
        return screen instanceof Screen chat
                && chat.getClass().getName().equals("net.minecraft.client.gui.screens.ChatScreen")
                && chat.getFocused() instanceof EditBox box && box.isFocused()
                && box.getValue().equals(typed ? query : "");
    }

    public void type(Object screen) {
        if (!ready(screen, false)) throw new IllegalStateException("Expected the empty chat field");
        CreativeInput.type((Screen) screen, query, CreativeInput.classic(version));
    }

    public void submit(Minecraft mc, Object screen) {
        if (!ready(screen, true)) throw new IllegalStateException("Unexpected chat contents");
        if (mod.equals("wits")) {
            var messages = messages(mc);
            previous = messages.isEmpty() ? null : messages.get(0);
        }
        CreativeInput.tap((Screen) screen, InputConstants.KEY_RETURN, CreativeInput.classic(version));
    }

    private List<?> messages(Minecraft mc) {
        try {
            Object hud = version.equals("26.2") || version.equals("26.3")
                    ? mc.gui.getClass().getField("hud").get(mc.gui) : mc.gui;
            var chat = hud.getClass().getMethod("getChat").invoke(hud);
            var messages = ChatComponent.class.getDeclaredField("allMessages");
            messages.setAccessible(true);
            return (List<?>) messages.get(chat);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot observe chat feedback", failure);
        }
    }

    public boolean answered(Minecraft mc) {
        // Colorwheel logs the value, checked separately in the pack launcher.
        if (!mod.equals("wits")) return true;
        for (Object message : messages(mc)) {
            if (message == previous) break;
            try {
                var content = (Component) message.getClass().getMethod("content").invoke(message);
                // Placing a template does not register a structure start in the flat world.
                if (content.getString().equals("There's no structures at your location.")) return true;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read WITS reply", failure);
            }
        }
        return false;
    }
}
