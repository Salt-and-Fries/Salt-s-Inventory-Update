package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Commands submitted through the configured chat key and actual edit field. */
public final class PackChat {
    public final String name;
    public final String mod;
    private final String query;
    private final String version;
    private final Predicate<Component> expected;
    private Object previous;

    public PackChat(String version, boolean wits) {
        // Placing a template does not register a structure start in the flat world.
        this(version, wits ? "wits" : "pack-chat", wits ? "wits" : "colorwheel",
                wits ? "/wits" : "/colorwheel alertIncompatiblePack",
                wits ? Component.literal("There's no structures at your location.") : null);
    }

    PackChat(String version, String label, String mod, String command, Component expected) {
        this(version, label, mod, command, matching(expected));
    }

    private static Predicate<Component> matching(Component expected) {
        return expected == null ? null : message -> message.getString().equals(expected.getString());
    }

    PackChat(String version, String label, String mod, String command, Predicate<Component> expected) {
        this.version = version;
        this.name = label;
        this.mod = mod;
        this.query = command;
        this.expected = expected;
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
        if (expected != null) previous = HudEvidence.latest(HudEvidence.hud(mc, version));
        CreativeInput.tap((Screen) screen, InputConstants.KEY_RETURN, CreativeInput.classic(version));
    }

    public boolean answered(Minecraft mc) {
        // Colorwheel logs the value, checked separately in the pack launcher.
        // The desktop schedules these stages before the mod language packs have loaded.
        return expected == null || HudEvidence.received(HudEvidence.hud(mc, version), previous, expected);
    }
}
