package org.siu.fixture;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

public final class StellarTablet {
    public static final String CARD = "stellaris:sd_card";
    public static final String READER = "stellaris:sd_card_reader";

    public static final String PLANETS = "stellaris:planet_selection_menu";

    private StellarTablet() {}

    /** The 1.4 entry reader replaces the screen but keeps the same live TabletMenu. */
    public enum Article {
        SECTION("st-section"), READ("st-article"), BACK("st-section-back"), HOME("st-home");

        public final String label;

        Article(String label) { this.label = label; }

        public void press(Screen page) {
            if (this == BACK || this == HOME) {
                back(page);
                return;
            }
            String name = this == SECTION ? "TexturedButton" : "TabletButton";
            for (var child : page.children()) {
                if (child instanceof AbstractWidget button && button.visible && button.active
                        && name.equals(button.getClass().getSimpleName())) {
                    HostedInput.click(page, "1.21.1", button.getX() + 8, button.getY() + 8);
                    return;
                }
            }
            throw new IllegalStateException("Missing tablet control " + label);
        }

        public boolean shown(Screen page) {
            if (page == null) return false;
            if (this == HOME) return page.getClass().getSimpleName().equals("TabletMainScreen");
            if (!page.getClass().getSimpleName().equals("TabletEntryScreen")) return false;
            String article = (String) field(page, "currentPage");
            // TabletEntryScreen updates visibility *after* drawing children.
            // Wait for that render and then let the next frame draw the new page.
            var widget = (AbstractWidget) field(page, "widget");
            return this == READ ? article.contains(":") && widget.visible
                    : article.equals("main") && !widget.visible
                    && page.children().stream().anyMatch(child -> child instanceof AbstractWidget button
                            && button.visible && button.active && button.getClass().getSimpleName().equals("TabletButton"));
        }
    }

    public static void openStats(Screen page) {
        var button = icon(page, "stats");
        HostedInput.click(page, "26.1.2", button.getX() + 8, button.getY() + 8);
    }

    public static boolean statsShown(Screen page) {
        if (page == null || !page.getClass().getSimpleName().equals("StatsApplicationScreen")) return false;
        return field(page, "scrollableContainer") instanceof net.minecraft.client.gui.components.events.ContainerEventHandler list
                && list.children().stream().filter(row -> row.getClass().getSimpleName().equals("StatWidget")).count() == 4;
    }

    public static void selectPlanet(Screen page) {
        var list = (AbstractWidget) field(page, "container");
        HostedInput.click(page, "26.1.2", list.getX() + 32, list.getY() + 15);
    }

    public static boolean onFoot(Screen page) {
        if (page == null || !page.getClass().getSimpleName().equals("PlanetSelectionAppScreen")) return false;
        try {
            var type = page.getClass();
            return field(page, "selectedPlanet") != null && type.getMethod("canGoBack").invoke(page).equals(true)
                    && type.getMethod("isTeleportButtonVisible").invoke(page).equals(false)
                    && type.getMethod("isSelectPlanetButtonVisible").invoke(page).equals(false);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect flight controls", error);
        }
    }

    private static Object field(Screen page, String name) {
        try {
            var property = page.getClass().getDeclaredField(name);
            property.setAccessible(true);
            return property.get(page);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Stellaris " + name, error);
        }
    }

    /** Applications come from an unordered registry. Use the actual icon, not an index. */
    public static AbstractWidget icon(Screen screen, String name) {
        for (var child : screen.children()) {
            if (!(child instanceof AbstractWidget button) || !button.getClass().getSimpleName().equals("TexturedButton"))
                continue;
            try {
                Object texture = button.getClass().getField("buttonTexture").get(button);
                if (("stellaris:icon/" + name + "_app").equals(String.valueOf(texture))) return button;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect Stellaris app icon", error);
            }
        }
        throw new IllegalStateException("Missing tablet app " + name);
    }

    public static Slot input(AbstractContainerMenu menu, Player player) {
        return menu.slots.stream().filter(slot -> slot.container != player.getInventory()).findFirst().orElseThrow();
    }

    public static void back(Screen page) {
        // The two publisher namespaces correspond to the legacy integer and newer KeyEvent handlers.
        CreativeInput.tap(page, 256, page.getClass().getName().startsWith("com.st0x0ef.stellaris."));
    }

    public static boolean selected(Screen screen) {
        return plan(screen) != null;
    }

    static Object plan(Screen screen) {
        return field(screen, "selectedRecipe");
    }
}
