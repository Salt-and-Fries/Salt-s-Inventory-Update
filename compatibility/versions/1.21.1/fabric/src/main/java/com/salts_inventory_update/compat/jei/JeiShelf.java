package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.Edge;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTab;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind;
import com.salts_inventory_update.api.client.recipebrowser.RecipeShelf;
import java.util.AbstractList;
import java.util.EnumMap;
import java.util.List;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import mezz.jei.common.input.InputPhase;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.elements.IconButton;
import mezz.jei.gui.ingredients.IngredientFilter;
import net.minecraft.network.chat.Component;

/** Clone the button wrappers so positioning SIU never moves JEI's inventory overlay. */
final class JeiShelf implements RecipeShelf {
    private record NativeButton(IIconButtonController controller, IconButton widget) {}
    private final EnumMap<Action, NativeButton> buttons = new EnumMap<>(Action.class);
    private final IngredientFilter catalog;
    private final BookmarkOverlay bookmarks;

    JeiShelf(IJeiRuntime runtime) {
        bookmarks = (BookmarkOverlay) runtime.getBookmarkOverlay();
        catalog = field(runtime.getIngredientFilter(), "ingredientFilter", IngredientFilter.class);
        bind(Action.SETTINGS, runtime.getIngredientListOverlay(), "configButton");
        bind(Action.BOOKMARKS, runtime.getBookmarkOverlay(), "bookmarkButton");
        bind(Action.HISTORY, runtime.getBookmarkOverlay(), "historyButton");
    }

    private void bind(Action key, Object overlay, String name) {
        var original = field(overlay, name, IconButton.class);
        var controller = field(original, "controller", IIconButtonController.class);
        buttons.put(key, new NativeButton(controller, new IconButton(controller)));
    }

    // JEI's API exposes type-specific slices only. The real sorted list and overlay
    // controllers are private in 19.69. Resolve their handles once per desktop.
    private static <T> T field(Object target, String key, Class<T> type) {
        try {
            var value = target.getClass().getDeclaredField(key);
            value.setAccessible(true);
            return type.cast(value.get(target));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind JEI overlay control " + key, failure);
        }
    }

    // The config API is nested in JEI's loader jar. Read its public values on layout only.
    private static int limit(IIngredientGridConfig grid, String key) {
        try {
            var setting = IIngredientGridConfig.class.getMethod(key);
            return (int) setting.getReturnType().getMethod("get").invoke(setting.invoke(grid));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read JEI grid " + key, failure);
        }
    }

    @Override public int preferredWidth(int screenWidth) {
        return limit(Internal.getClientConfigs().getIngredientListConfig(), "maxColumns") * 18 + 6;
    }

    @Override
    public Layout layout(Edge edge, boolean catalog, Box area, boolean empty) {
        int width = (area.width() - 6) / 18 * 18;
        int x = catalog ? area.right() - 6 - width : area.x() + 6;
        int top = area.y() + 6, bottom = area.bottom() - 26;
        boolean pages = catalog || !empty;
        int gridY = pages ? top + 22 : top;
        var tools = catalog ? List.of(tool(Action.SETTINGS, x + width - 20, bottom, edge))
            : List.of(tool(Action.BOOKMARKS, x, bottom, edge), tool(Action.HISTORY, x + 22, bottom, edge));
        var configs = Internal.getClientConfigs();
        int maxRows = limit(catalog ? configs.getIngredientListConfig() : configs.getBookmarkListConfig(), "maxRows");
        return new Layout(new Box(x, gridY, width, Math.min(bottom - gridY - 2, 18 * maxRows)),
            pages ? new Box(x, top, 20, 20) : Box.EMPTY,
            pages ? new Box(x + width - 20, top, 20, 20) : Box.EMPTY,
            catalog ? new Box(x, bottom, width - 20, 20) : Box.EMPTY, tools);
    }

    private Tool tool(Action action, int x, int y, Edge edge) {
        buttons.get(action).widget().updateBounds(new ImmutableRect2i(x, y, 20, 20));
        return new Tool(action, new Box(x, y, 20, 20), edge);
    }

    @Override
    public List<RecipeBrowserEntry> entries(RecipeBrowserAccess access, RecipeBrowserTab tab, Edge edge) {
        if (tab.kind() != RecipeBrowserTabKind.INGREDIENTS) {
            if (tab.kind() == RecipeBrowserTabKind.FAVORITES && !Internal.getClientToggleState().isBookmarkEnabled()) return List.of();
            return access.filteredEntries(tab);
        }
        var elements = catalog.getElements();
        return new AbstractList<>() {
            @Override public int size() { return elements.size(); }
            @Override public RecipeBrowserEntry get(int index) {
                var value = elements.get(index).getTypedIngredient();
                return new RecipeBrowserEntry(value.getType().getUid(), value.getType(), value.getIngredient());
            }
        };
    }

    @Override
    public void render(Tool tool, GuiGraphicsExtractor graphics, int mx, int my) {
        var widget = buttons.get(tool.action()).widget();
        widget.draw(graphics.unwrap(), mx, my, 0);
        if (widget.isMouseOver(mx, my)) widget.drawTooltips(graphics.unwrap(), mx, my);
    }

    @Override
    public void press(Tool tool, int button) {
        if (button != 0) return;
        if (tool.action() == Action.BOOKMARKS) {
            // The native bookmark controller also checks the hidden container's available width.
            if (!bookmarks.getBookmarkList().isEmpty()) Internal.getClientToggleState().toggleBookmarkEnabled();
        } else {
            var b = tool.box();
            var controller = buttons.get(tool.action()).controller();
            UserInput.fromVanilla(b.x() + 10.0, b.y() + 10.0, button, InputPhase.RELEASE).ifPresent(controller::onPress);
        }
    }

    @Override public Component tooltip(Tool tool) { return Component.empty(); }
}
