package com.salts_inventory_update.api.client.recipebrowser;

import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.Edge;
import java.util.List;
import net.minecraft.network.chat.Component;

/** One instance per desktop. Native controls share their screen coordinates with pointer routing. */
public interface RecipeShelf {
    record Box(int x, int y, int width, int height) {
        public static final Box EMPTY = new Box(0, 0, 0, 0);
        public boolean has(double px, double py) {
            return px >= x && py >= y && px < right() && py < bottom();
        }
        public int right() { return x + width; }
        public int bottom() { return y + height; }
    }

    enum Action { BOOKMARKS, HISTORY, SETTINGS, MODE, TREE, ADD_FAVORITE, CRAFTABLES }
    record Tool(Action action, Box box, Edge edge) {}
    record Layout(Box grid, Box previous, Box next, int labelY, Box search, List<Tool> tools) {
        public Tool toolAt(double x, double y) {
            for (Tool tool : tools) if (tool.box().has(x, y)) return tool;
            return null;
        }
    }

    /** Preferred width excludes the resize edge. Layout receives the available area without that edge. */
    int preferredWidth(int screenWidth);
    Layout layout(Edge edge, boolean catalog, Box area, boolean empty);
    interface Paging {
        int page();
        int pages();
        void step(int delta);
    }

    /** Return true when the browser drew both page controls and the counter. */
    default boolean renderHeader(Layout layout, Paging paging, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        return false;
    }
    void render(Tool tool, GuiGraphicsExtractor graphics, int mouseX, int mouseY);
    void press(Tool tool, int button);
    Component tooltip(Tool tool);

    default List<RecipeBrowserEntry> entries(RecipeBrowserAccess browser, RecipeBrowserTab tab, Edge edge) {
        return browser.filteredEntries(tab);
    }
    default void searchFocused() {}
    default RecipeBrowserEntry panelEntry(Edge edge, double x, double y) { return null; }
    default boolean captures(Edge edge, double x, double y) { return false; }
    default void panelClick(double x, double y, int button) {}
    default void panelScroll(double x, double y, double dx, double dy) {}
    default void reset() {}
}
