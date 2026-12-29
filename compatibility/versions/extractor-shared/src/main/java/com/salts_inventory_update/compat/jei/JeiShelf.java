package com.salts_inventory_update.compat.jei;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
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
import mezz.jei.common.config.HistoryDisplaySide;
import mezz.jei.gui.startup.OverlayHelper;
import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import mezz.jei.gui.overlay.bookmarks.history.LookupHistoryOverlay;
import mezz.jei.gui.overlay.ingredients.IngredientGridWithNavigation;
import mezz.jei.common.util.ImmutablePoint2i;
import mezz.jei.common.input.InputPhase;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.PageNavigation;
import mezz.jei.gui.input.IPaged;
import mezz.jei.gui.elements.IconButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import mezz.jei.gui.ingredients.IngredientFilter;
import net.minecraft.network.chat.Component;

/** Clone the button wrappers so positioning SIU never moves JEI's inventory overlay. */
final class JeiShelf implements RecipeShelf {
    private record NativeButton(IIconButtonController controller, IconButton widget) {}
    private final EnumMap<Action, NativeButton> buttons = new EnumMap<>(Action.class);
    private final IngredientFilter catalog;
    private final BookmarkOverlay bookmarks;
    private final LookupHistoryOverlay history;
    private final IngredientGridWithNavigation historyGrid;
    private final Edge historySide;
    private final java.util.Map<Paging, Header> headers = new java.util.IdentityHashMap<>();

    private static final class Header implements IPaged {
        private final Paging paging;
        private final PageNavigation navigation;
        private Layout lastLayout;
        private int lastPage = -1, lastCount = -1;

        Header(Paging paging) {
            this.paging = paging;
            navigation = new PageNavigation(this, false);
        }

        @Override public boolean nextPage() { paging.step(1); return hasNext(); }
        @Override public boolean previousPage() { paging.step(-1); return hasPrevious(); }
        @Override public boolean hasNext() { return paging.pages() > 1; }
        @Override public boolean hasPrevious() { return paging.pages() > 1; }
        @Override public int getPageCount() { return paging.pages(); }
        @Override public int getPageNumber() { return paging.page(); }

        void draw(Layout layout, GuiGraphicsExtractor graphics, int mx, int my) {
            if (layout != lastLayout) {
                var start = layout.previous();
                navigation.updateBounds(new ImmutableRect2i(start.x(), start.y(), layout.next().right() - start.x(), start.height()));
                lastLayout = layout;
            }
            if (lastPage != paging.page() || lastCount != paging.pages()) {
                navigation.updatePageNumber();
                lastPage = paging.page();
                lastCount = paging.pages();
            }
            navigation.draw(Minecraft.getInstance(), graphics, mx, my, 0);
        }
    }

    @Override
    public boolean renderHeader(Layout layout, Paging paging, GuiGraphicsExtractor graphics, int mx, int my) {
        headers.computeIfAbsent(paging, Header::new).draw(layout, graphics, mx, my);
        return true;
    }

    // JEI clears its vanilla overlay layout when the desktop takes over the screen.
    // Share the actual history source and settings, but keep the desktop's grid independent.
    // Grid listeners are registered and removed by JEI for the lifetime of its runtime.
    record History(LookupHistoryOverlay overlay, IngredientGridWithNavigation grid) {
        static History create(IJeiRuntime runtime, LookupHistoryOverlay original, Edge edge) {
            var source = original.getLookupHistory();
            var config = field(original, "historyListConfig", IIngredientGridConfig.class);
            var configs = Internal.getClientConfigs();
            var grid = OverlayHelper.createIngredientGridWithNavigation("DesktopLookupHistory", source,
                runtime.getIngredientManager(), config, Internal.getKeyMappings(), configs.getIngredientFilterConfig(),
                configs.getClientConfig(), Internal.getClientToggleState(), Internal.getServerConnection(),
                runtime.getJeiHelpers().getColorHelper(), runtime.getScreenHelper(), false);
            return new History(new LookupHistoryOverlay(source, grid, config, configs.getClientConfig(),
                edge == Edge.LEFT ? HistoryDisplaySide.LEFT : HistoryDisplaySide.RIGHT), grid);
        }
    }

    JeiShelf(IJeiRuntime runtime, EnumMap<Edge, History> histories) {
        bookmarks = (BookmarkOverlay) runtime.getBookmarkOverlay();
        var left = field(bookmarks, "lookupHistoryOverlay", LookupHistoryOverlay.class);
        historySide = left.isDisplayedOnThisSide() ? Edge.LEFT : Edge.RIGHT;
        var panel = histories.computeIfAbsent(historySide, edge -> History.create(runtime, edge == Edge.LEFT
            ? left : field(runtime.getIngredientListOverlay(), "lookupHistoryOverlay", LookupHistoryOverlay.class), edge));
        history = panel.overlay();
        historyGrid = panel.grid();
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
    // controllers are private. Resolve their handles once per desktop.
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
        // JEI's lookup history has its own pager and lives below the current list.
        if (edge == historySide) {
            int height = Math.min(history.getDisplayHeight(), bottom - gridY - 26);
            if (height > 0) {
                history.updateBounds(new ImmutableRect2i(x, bottom - 2 - height, width, height),
                    java.util.Set.of(), ImmutablePoint2i.ORIGIN);
                history.updateLayout();
                if (history.isListDisplayed()) bottom -= height + 4;
            }
        }
        var configs = Internal.getClientConfigs();
        int maxRows = limit(catalog ? configs.getIngredientListConfig() : configs.getBookmarkListConfig(), "maxRows");
        return new Layout(new Box(x, gridY, width, Math.min(bottom - gridY - 2, 18 * maxRows)),
            pages ? new Box(x, top, 20, 20) : Box.EMPTY,
            pages ? new Box(x + width - 20, top, 20, 20) : Box.EMPTY,
            top + 6, catalog ? new Box(x, area.bottom() - 26, width - 20, 20) : Box.EMPTY, tools);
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
        if (tool.edge() == historySide && tool.action() != Action.BOOKMARKS && history.isListDisplayed()) {
            history.draw(Minecraft.getInstance(), graphics, mx, my, 0);
        }
        var widget = buttons.get(tool.action()).widget();
        widget.tick();
        widget.draw(graphics, mx, my, 0);
        if (widget.isMouseOver(mx, my)) widget.drawTooltips(graphics, mx, my);
    }

    @Override
    public void press(Tool tool, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return;
        if (tool.action() == Action.BOOKMARKS) {
            // The native bookmark controller also checks the hidden container's available width.
            if (!bookmarks.getBookmarkList().isEmpty()) Internal.getClientToggleState().toggleBookmarkEnabled();
        } else {
            var b = tool.box();
            var controller = buttons.get(tool.action()).controller();
            var event = new MouseButtonEvent(b.x() + 10.0, b.y() + 10.0, new MouseButtonInfo(button, 0));
            UserInput.fromVanilla(event, false, InputPhase.RELEASE).ifPresent(controller::onPress);
        }
    }

    @Override
    public RecipeBrowserEntry panelEntry(Edge edge, double x, double y) {
        if (edge != historySide || !history.isListDisplayed() || !history.getArea().contains(x, y)) return null;
        var ingredient = history.getIngredientUnderMouse(x, y).findFirst().orElse(null);
        if (ingredient == null) return null;
        var value = ingredient.getTypedIngredient();
        return new RecipeBrowserEntry(value.getType().getUid(), value.getType(), value.getIngredient());
    }

    @Override public boolean captures(Edge edge, double x, double y) {
        return edge == historySide && history.isListDisplayed() && (historyGrid.getNextPageButtonArea().contains(x, y)
            || historyGrid.getBackButtonArea().contains(x, y));
    }

    @Override public void panelClick(double x, double y, int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT) panelScroll(x, y, 0, historyGrid.getNextPageButtonArea().contains(x, y) ? -1 : 1);
    }

    @Override public void panelScroll(double x, double y, double dx, double dy) {
        if (dy < 0) historyGrid.getPageDelegate().nextPage();
        if (dy > 0) historyGrid.getPageDelegate().previousPage();
    }

    @Override public Component tooltip(Tool tool) { return Component.empty(); }
}
