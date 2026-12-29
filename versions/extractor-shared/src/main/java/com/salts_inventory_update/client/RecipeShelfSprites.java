package com.salts_inventory_update.client;

import net.minecraft.client.renderer.RenderPipelines;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.Edge;
import com.salts_inventory_update.api.client.recipebrowser.RecipeShelf.Box;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Core-owned artwork only. The browser renders its own navigation, tools and catalog. */
final class RecipeShelfSprites {
    private static final int GRIP_HEIGHT = 24;
    private static final States RAIL = new States("rail");
    private static final States GRIP = new States("grip");
    private static final Identifier HORIZONTAL_RAIL = texture("rail_horizontal");

    private record States(Identifier normal, Identifier highlighted) {
        States(String name) {
            this(texture(name), texture(name + "_highlighted"));
        }

        Identifier select(boolean hot) {
            return hot ? highlighted : normal;
        }
    }

    private static Identifier texture(String name) {
        return WindowedInventoryClient.id("textures/gui/recipe_browser/shelves/" + name + ".png");
    }

    private final States openTab, closedTab;

    RecipeShelfSprites(Edge edge) {
        String prefix = "tab_" + edge.name().toLowerCase(Locale.ROOT);
        openTab = new States(prefix + "_open");
        closedTab = new States(prefix + "_closed");
    }

    void draw(GuiGraphicsExtractor gui, RecipeShelves.Shelf shelf, int mx, int my, boolean dragging) {
        Box tab = shelf.handle;
        boolean hot = shelf.open && (dragging || shelf.grip.has(mx, my));
        if (shelf.open && !shelf.vertical() && !hot) return;

        if (shelf.open) {
            Box rail = shelf.grip;
            draw(gui, shelf.vertical() ? RAIL.select(hot) : HORIZONTAL_RAIL,
                rail.x(), rail.y(), rail.width(), rail.height());
            if (shelf.vertical()) {
                int y = rail.y() + (rail.height() - GRIP_HEIGHT) / 2;
                draw(gui, GRIP.select(hot), rail.x(), y, rail.width(), GRIP_HEIGHT);
            }
        }
        var sprite = (shelf.open ? openTab : closedTab).select(tab.has(mx, my));
        draw(gui, sprite, tab.x(), tab.y(), tab.width(), tab.height());
    }

    // Each file covers its entire destination, including higher-resolution pack replacements.
    private static void draw(GuiGraphicsExtractor gui, Identifier texture, int x, int y, int width, int height) {
        gui.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0F, 0F, width, height, width, height);
    }
}
