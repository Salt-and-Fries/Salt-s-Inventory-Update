package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/** Commands submitted through the configured chat key and actual edit field. */
public final class PackChat {
    public final String name;
    public final String mod;
    private final String query;
    private final String version;
    private final Predicate<Component> expected;
    private Object previous;

    /** Ask the Fabric config port about a real registered file. Never activate the file link. */
    public static Optional<PackChat> configFile(String scenario, String version) {
        String mod = switch (version) {
            case "1.20.1" -> scenario.equals("dank") ? "dankstorage" : null;
            case "1.21.1", "1.21.11" -> scenario.equals("elevators") ? "elevatorid" : null;
            default -> scenario.equals("building") ? "measurements" : null;
        };
        if (mod == null) return Optional.empty();
        String kind = mod.equals("elevatorid") ? "server" : "client";
        String file = mod + "-" + kind + ".toml";
        String command = version.equals("1.21.1") ? "/config " : "/config showfile ";
        // Newer ports serialize ModConfig.Type by enum name. The file still uses its lower-case extension.
        if (!CreativeInput.classic(version)) kind = kind.toUpperCase(java.util.Locale.ROOT);
        return Optional.of(new PackChat(version, "config-file", "forgeconfigapiport", command + mod + " " + kind,
                message -> fileLink(message, file, CreativeInput.classic(version))));
    }

    private static boolean fileLink(Component message, String file, boolean classic) {
        return message.<Boolean>visit((style, text) -> {
            var click = style.getClickEvent();
            if (click == null || !file.equals(text)) return Optional.empty();
            try {
                var type = click.getClass();
                var action = (Enum<?>) type.getMethod(classic ? "getAction" : "action").invoke(click);
                if (!action.name().equals("OPEN_FILE")) return Optional.empty();
                String target = (String) type.getMethod(classic ? "getValue" : "path").invoke(click);
                return Optional.of(Path.of(target).getFileName().toString().equals(file));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unable to inspect the configuration link", failure);
            }
        }, Style.EMPTY).orElse(false);
    }

    /** Read only. Inspect the publisher's link without copying anything or opening local files. */
    public static PackChat modList(String version) {
        return new PackChat(version, "mod-diff", "crash_assistant", "/crash_assistant modlist diff", message -> {
            boolean disabled = message.getString().contains("Mod list feature is disabled!");
            String label = disabled ? "[mod config]" : "copy mod list diff";
            String expected = disabled ? "OPEN_FILE" : "COPY_TO_CLIPBOARD";
            return message.<Boolean>visit((style, text) -> {
                var click = style.getClickEvent();
                if (click == null || style.getHoverEvent() == null || !text.contains(label)) return Optional.empty();
                try {
                    var action = click.getClass().getMethod(CreativeInput.classic(version) ? "getAction" : "action");
                    return Optional.of(((Enum<?>) action.invoke(click)).name().equals(expected));
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot inspect the mod-list reply", failure);
                }
            }, Style.EMPTY).orElse(false);
        });
    }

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
