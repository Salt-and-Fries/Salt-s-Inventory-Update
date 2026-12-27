package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;

/** Use the publisher's real discovery criteria and Minecraft's own tab hit tests. */
public final class DiscoveryTabs {
    private DiscoveryTabs() {}
    public static final List<String> MODS = List.of("mns", "mes", "mvs", "mss", "nullscape");

    public record Editor(String label, String back, String mod, boolean cloth,
                         java.util.function.Function<Screen, Screen> open) {}

    public static List<Editor> editors(boolean yungs, boolean fabric, boolean cloth, String version) {
        if (!yungs) return List.of(new Editor("moogs-settings", "moogs-return", "moogs_structures",
                cloth, screen -> settings(screen, cloth)));
        if (!fabric) return List.of();
        return java.util.Arrays.stream(YungSites.Settings.values()).map(entry ->
                new Editor("settings-" + entry.mod, "settings-" + entry.mod + "-return", entry.mod,
                        true, screen -> entry.open(screen, version))).toList();
    }

    public static String id(String mod) {
        return switch (mod) {
            case "betterdeserttemples" -> "betterdeserttemples:temple_entry";
            case "betterdungeons" -> "betterdungeons:small_nether_dungeon";
            case "fortress" -> "minecraft:nether/find_fortress";
            case "stronghold" -> "minecraft:story/follow_ender_eye";
            case "diamonds" -> "minecraft:story/mine_diamond";
            case "greenwood" -> "dungeons_arise:find_greenwood_pub";
            case "dungeons_arise" -> "dungeons_arise:find_lighthouse";
            default -> mod + ":root";
        };
    }

    public static void grant(List<String> mods, Consumer<String> command) {
        for (var mod : mods) command.accept("advancement grant @a until " + id(mod));
    }

    public static AdvancementsScreen open(Minecraft mc) {
        return new AdvancementsScreen(mc.player.connection.getAdvancements());
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read advancement " + name, failure);
        }
    }

    private static boolean owns(Object key, String mod) {
        // 1.20.1 stores Advancement directly. Newer tabs key widgets by holder.
        if (key.getClass().getSimpleName().equals("Advancement")) {
            try {
                key = key.getClass().getMethod("getId").invoke(key);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing advancement ID", failure);
            }
        }
        return key.toString().equals(id(mod));
    }

    private static AdvancementTab tab(AdvancementsScreen screen, String mod) {
        var tabs = (Map<?, ?>) field(screen, "tabs");
        for (Object entry : tabs.values()) {
            var widgets = (Map<?, ?>) field(entry, "widgets");
            if (widgets.keySet().stream().anyMatch(key -> owns(key, mod))) return (AdvancementTab) entry;
        }
        return null;
    }

    public static boolean ready(Object screen, List<String> mods) {
        return screen instanceof AdvancementsScreen tree && mods.stream().allMatch(mod -> tab(tree, mod) != null);
    }

    public static void select(Object screen, String mod, String version) {
        var tree = (AdvancementsScreen) screen;
        var target = tab(tree, mod);
        int left = (tree.width - AdvancementsScreen.WINDOW_WIDTH) / 2;
        int top = (tree.height - AdvancementsScreen.WINDOW_HEIGHT) / 2;
        // Tab type is package-private on the oldest client. Probe only the four
        // strips around the frame, using the same hit test as Minecraft.
        for (int dy = -14; dy <= AdvancementsScreen.WINDOW_HEIGHT + 16; dy += 8) {
            for (int dx = -14; dx <= AdvancementsScreen.WINDOW_WIDTH + 16; dx += 8) {
                if (dx >= 0 && dy >= 0 && dx < AdvancementsScreen.WINDOW_WIDTH && dy < AdvancementsScreen.WINDOW_HEIGHT)
                    continue;
                if (target.isMouseOver(left, top, left + dx, top + dy)) {
                    HostedInput.click(tree, version, left + dx, top + dy);
                    return;
                }
            }
        }
        throw new IllegalStateException("No visible tab for " + mod);
    }

    public static boolean selected(Object screen, String mod) {
        if (!(screen instanceof AdvancementsScreen tree)) return false;
        var current = field(tree, "selectedTab");
        return current != null && current == tab(tree, mod);
    }

    static net.minecraft.advancements.AdvancementProgress selectedProgress(Object screen, String mod) {
        if (!(screen instanceof AdvancementsScreen tree)) return null;
        var current = field(tree, "selectedTab");
        if (current == null) return null;
        var widgets = (Map<?, ?>) field(current, "widgets");
        for (var entry : widgets.entrySet()) {
            if (owns(entry.getKey(), mod)) {
                return (net.minecraft.advancements.AdvancementProgress) field(entry.getValue(), "progress");
            }
        }
        return null;
    }

    /** Check the texture already requested by the visible tree, without loading one in the probe. */
    public static boolean mangroveBackdrop(Minecraft mc, Object screen) {
        try {
            var tab = field(screen, "selectedTab");
            var display = tab.getClass().getMethod("getDisplay").invoke(tab);
            var background = (java.util.Optional<?>) display.getClass().getMethod("getBackground").invoke(display);
            var asset = background.orElseThrow();
            var path = asset.getClass().getMethod("texturePath").invoke(asset);
            var loaded = (Map<?, ?>) field(mc.getTextureManager(), "byPath");
            var resources = net.minecraft.server.packs.resources.ResourceProvider.class
                    .getMethod("getResource", path.getClass()).invoke(mc.getResourceManager(), path);
            return path.toString().equals("minecraft:textures/block/mangrove_planks.png")
                    && ((java.util.Optional<?>) resources).isPresent() && loaded.get(path) != null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not inspect the rendered advancement background", failure);
        }
    }

    private static Screen settings(Screen parent, boolean cloth) {
        String prefix = "com.finndog.moogs_structures.client.";
        try {
            // Same factory and no-Cloth explanation used by the loader config extensions.
            if (cloth) return (Screen) Class.forName(prefix + "MoogsStructuresConfigScreen")
                    .getMethod("create", Screen.class).invoke(null, parent);
            return (Screen) Class.forName(prefix + "ClothRequiredScreen").getConstructor(Screen.class).newInstance(parent);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open Moog's settings", failure);
        }
    }

    public static void dismissSettings(Object screen, boolean cloth, String version) {
        // Cloth's Escape handling belongs to its Cancel control. Calling the
        // inherited Screen.onClose() directly can dismiss the parent as well.
        var back = cloth ? net.minecraft.network.chat.CommonComponents.GUI_CANCEL
                : net.minecraft.network.chat.CommonComponents.GUI_DONE;
        var settings = (Screen) screen;
        for (var child : settings.children()) {
            if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget
                    && widget.active && widget.visible && back.getString().equals(widget.getMessage().getString())) {
                HostedInput.click(settings, version, widget.getX() + widget.getWidth() / 2.0,
                        widget.getY() + widget.getHeight() / 2.0);
                return;
            }
        }
        throw new IllegalStateException("No return button on " + settings.getClass().getName());
    }

    public static boolean settingsOpen(Object screen, boolean cloth) {
        if (!(screen instanceof Screen settings) || settings.children().isEmpty()) return false;
        return cloth ? screen.getClass().getName().startsWith("me.shedaniel.clothconfig")
                : screen.getClass().getSimpleName().equals("ClothRequiredScreen");
    }
}
