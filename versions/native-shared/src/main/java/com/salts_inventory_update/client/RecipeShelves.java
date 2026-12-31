package com.salts_inventory_update.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopControllerTarget;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.Edge;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTab;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind;
import com.salts_inventory_update.api.client.recipebrowser.RecipeShelf;
import com.salts_inventory_update.api.client.recipebrowser.RecipeShelf.Box;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Screen-space surfaces. None participates in window placement, pinning or z-order. */
final class RecipeShelves {
    static final boolean ATTACHED_TO_WINDOWS = com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
    static final int CELL = 18, GRIP = 5, BUTTON = 16, TAB_Y = 4;
    private static final int HUD_SPACE = 50;

    static final class Shelf implements RecipeShelf.Paging {
        final Edge edge;
        final RecipeShelfSprites sprites;
        final List<RecipeBrowserTab> tabs = new ArrayList<>();
        List<RecipeBrowserEntry> entries = List.of();
        boolean open;
        int requested, page, selected, initialTab;
        RecipeShelf.Layout chrome;
        RecipeShelf provider;
        int gridX, gridY, cols, rows;
        Box body, handle, grip, prev, next;
        Shelf(Edge edge) {
            this.edge = edge;
            this.sprites = new RecipeShelfSprites(edge);
        }
        boolean vertical() { return edge == Edge.LEFT || edge == Edge.RIGHT; }
        int extent() { return vertical() ? body.width() : body.height(); }
        int capacity() { return cols * rows; }
        @Override public int page() { return page; }
        @Override public int pages() { return 1 + (entries.size() - 1) / capacity(); }
        @Override public void step(int delta) { page = Math.floorMod(page + delta, pages()); }
        void select(RecipeBrowserTabKind kind) {
            for (int i = 0; i < tabs.size(); i++) if (tabs.get(i).kind() == kind) {
                selected = i;
                page = 0;
                return;
            }
        }
        int indexAt(double x, double y) {
            if (x < gridX || y < gridY || x >= gridX + cols * CELL || y >= gridY + rows * CELL) return -1;
            int i = page * capacity() + ((int)y - gridY) / CELL * cols + ((int)x - gridX) / CELL;
            return i < entries.size() ? i : -1;
        }
        @Nullable RecipeBrowserEntry entryAt(double x, double y) {
            int index = indexAt(x, y);
            return index < 0 ? provider.panelEntry(edge, x, y) : entries.get(index);
        }
        void layout(Box bounds, RecipeShelf provider, boolean catalog, int anchor) {
            body = bounds;
            grip = switch (edge) {
                case LEFT -> new Box(body.right() - GRIP, 0, GRIP, body.height());
                case RIGHT -> new Box(body.x(), 0, GRIP, body.height());
                case TOP -> new Box(body.x(), body.bottom() - GRIP, body.width(), GRIP);
                case BOTTOM -> new Box(body.x(), body.y(), body.width(), GRIP);
            };
            if (!vertical()) handle = new Box(grip.x() + grip.width() / 2 - 10, grip.y(), 20, GRIP);
            var area = new Box(body.x() + (edge == Edge.RIGHT ? GRIP : 0), body.y() + (edge == Edge.BOTTOM ? GRIP : 0),
                body.width() - (vertical() ? GRIP : 0), body.height() - (vertical() ? 0 : GRIP));
            this.provider = provider;
            chrome = provider.layout(edge, catalog, area, entries.isEmpty());
            prev = chrome.previous();
            next = chrome.next();
            var grid = chrome.grid();
            cols = Math.max(1, grid.width() / CELL);
            rows = Math.max(1, grid.height() / CELL);
            gridX = grid.x() + (grid.width() - cols * CELL) / 2;
            gridY = grid.y();
            page = Math.min(anchor / capacity(), pages() - 1);
        }
    }

    RecipeShelf provider;
    final EnumMap<Edge, Shelf> byEdge = new EnumMap<>(Edge.class);
    private RecipeBrowserAccess owner;
    private RecipeBrowserAccess.Shelves config;
    private int width, height, leftY = TAB_Y;
    private String filter;
    private int refreshTicks;
    private double grab;
    private int resizeAnchor;
    Shelf resizing;
    Box search;
    boolean editing, suspended;
    int pressed = -1;

    RecipeShelves() {
        for (Edge edge : Edge.values()) byEdge.put(edge, new Shelf(edge));
    }

    Shelf index() { return byEdge.get(config.index()); }
    boolean active() {
        if (suspended) return false;
        for (Shelf s : byEdge.values()) if (s.open) return true;
        return false;
    }
    void resetPointer() { resizing = null; pressed = -1; editing = false; }
    void suspend() {
        resetPointer();
        suspended = ATTACHED_TO_WINDOWS || suspended || active();
    }
    void resume() {
        if (!suspended) return;
        suspended = false;
        if (active()) refresh();
    }
    void close() {
        resetPointer();
        suspended = false;
        for (Shelf s : byEdge.values()) {
            s.open = false;
            s.entries = List.of();
            s.page = 0;
            s.selected = s.initialTab;
        }
        search = null;
        if (provider != null) provider.reset();
        if (width > 0) layout(width, height); // Closing by hotkey also returns the tabs to the screen edges.
    }
    private String stateKey() { return "local:recipe-shelves:" + owner.source().id(); }

    void save(@Nullable String world) {
        if (owner == null) return;
        var tag = new net.minecraft.nbt.CompoundTag();
        for (Shelf shelf : byEdge.values()) {
            tag.putInt(shelf.edge.name(), shelf.requested);
            if (ATTACHED_TO_WINDOWS) tag.putBoolean(shelf.edge.name() + "Open", shelf.open);
        }
        var state = new DesktopWindowStateStore.WindowState();
        state.localState(tag);
        DesktopWindowStateStore.client().save(world, stateKey(), state);
    }

    boolean prepare(RecipeBrowserAccess access, int w, int h, @Nullable String world) {
        if (owner != access || config == null) {
            close();
            owner = access;
            config = access.isAvailable() ? access.shelves() : null;
            if (config == null) return false;
            provider = access.openShelf();
            loadTabs();
            var state = DesktopWindowStateStore.client().load(world, stateKey());
            for (Shelf shelf : byEdge.values()) {
                shelf.initialTab = shelf.selected;
                shelf.requested = 0;
            }
            close();
            state.ifPresent(saved -> ShelfWidths.restore(saved, byEdge.values()));
            layout(w, h);
            if (active()) refresh();
        } else if (width != w || height != h) layout(w, h);
        if (active() && !java.util.Objects.equals(filter, owner.filterText())) {
            for (Shelf s : byEdge.values()) s.page = 0;
            refresh();
        }
        return true;
    }
    private void loadTabs() {
        for (Shelf s : byEdge.values()) s.tabs.clear();
        for (var tab : owner.tabs()) {
            Edge edge = switch (tab.kind()) {
                case INGREDIENTS -> config.index();
                case FAVORITES -> config.favorites();
                case RECENT -> config.recent();
            };
            var tabs = byEdge.get(edge).tabs;
            if (tab.kind() != RecipeBrowserTabKind.INGREDIENTS || tabs.stream().noneMatch(t -> t.kind() == tab.kind())) tabs.add(tab);
        }
        for (Shelf s : byEdge.values()) {
            s.selected = 0;
            if (s == index()) {
                for (int i = 0; i < s.tabs.size(); i++) {
                    var tab = s.tabs.get(i);
                    if (tab.kind() == RecipeBrowserTabKind.INGREDIENTS) {
                        s.selected = i;
                        break;
                    }
                }
            }
        }
    }
    void refresh() {
        filter = owner.filterText();
        boolean resized = false;
        for (Shelf s : byEdge.values()) {
            boolean empty = s.entries.isEmpty();
            s.entries = s.open && !s.tabs.isEmpty() ? provider.entries(owner, s.tabs.get(s.selected), s.edge) : List.of();
            if (s.open) {
                resized |= empty != s.entries.isEmpty();
                s.page = Math.min(s.page, s.pages() - 1);
            }
        }
        if (resized) layout(width, height);
        refreshTicks = 10;
    }
    void invalidate() {
        if (owner == null) return;
        close();
        config = null;
        owner = null;
        provider = null;
        for (Shelf s : byEdge.values()) s.tabs.clear();
    }
    void leftHandleY(int y) {
        if (leftY == y) return;
        leftY = y;
        Shelf left = byEdge.get(Edge.LEFT);
        if (!left.open && left.handle != null) left.handle = new Box(0, leftY, BUTTON, BUTTON);
    }
    void tick() {
        // Asynchronous filter results and native favorites can change without a keystroke.
        if (active() && --refreshTicks <= 0) refresh();
    }
    void toggle(Shelf s) {
        s.open = !s.open;
        editing = false;
        layout(width, height);
        refresh();
    }
    void openBrowser() {
        // Mirrored or horizontal catalogs can have the results on a different edge.
        index().open = true;
        byEdge.get(Edge.RIGHT).open = true;
        layout(width, height);
        refresh();
    }
    void focus() {
        if (!index().open || search == null) openBrowser();
        provider.searchFocused();
        index().select(RecipeBrowserTabKind.INGREDIENTS);
        refresh();
        editing = true;
    }
    @Nullable Shelf at(double x, double y) {
        for (Shelf s : byEdge.values()) {
            if (!s.tabs.isEmpty() && (s.handle.has(x,y) || s.open && s.body.has(x,y))) return s;
        }
        return null;
    }
    boolean covers(double x, double y) {
        return !suspended && at(x, y) != null;
    }
    void press(Shelf shelf, RecipeShelf.Tool tool, int button) {
        provider.press(tool, button);
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            switch (tool.action()) {
                case HISTORY -> layout(width, height);
                case MODE, CRAFTABLES -> shelf.page = 0;
                default -> {}
            }
        }
        refresh();
    }
    // Controller workspaces scale and move windows independently. Shelf targets always
    // use the same absolute GUI coordinates as the mouse and the rendered overlay.
    List<DesktopControllerTarget> targets() {
        if (suspended || config == null) return List.of();
        var result = new ArrayList<DesktopControllerTarget>();
        for (Shelf s : byEdge.values()) {
            if (s.tabs.isEmpty()) continue;
            addControl(result, "browser-toggle", s.handle);
            if (!s.open) continue;
            addControl(result, "browser-page", s.prev);
            addControl(result, "browser-page", s.next);
            for (var tool : s.chrome.tools()) addControl(result, "browser-tools", tool.box());
            String group = s == index() ? "browser-catalog" : "browser-" + s.edge;
            int count = Math.min(s.capacity(), s.entries.size() - s.page * s.capacity());
            for (int i = 0; i < count; i++) {
                int row = i / s.cols, col = i % s.cols;
                int x = s.gridX + col * CELL, y = s.gridY + row * CELL;
                if (!provider.captures(s.edge, x + CELL / 2, y + CELL / 2)) {
                    result.add(new DesktopControllerTarget(group, row, col, x, y, CELL, CELL));
                }
            }
        }
        if (search != null) addControl(result, "browser-search", search);
        return result;
    }

    private static void addControl(List<DesktopControllerTarget> targets, String group, Box box) {
        if (box.width() > 0 && box.height() > 0) {
            targets.add(new DesktopControllerTarget(group, box.y(), box.x(), box.x(), box.y(), box.width(), box.height()));
        }
    }

    void beginResize(Shelf s, double x, double y) {
        resizing = s;
        resizeAnchor = s.page * s.capacity();
        grab = pointerSize(s, x, y) - s.extent();
    }
    private double pointerSize(Shelf s, double x, double y) {
        return switch (s.edge) {
            case LEFT -> x;
            case RIGHT -> width - x;
            case TOP -> y;
            case BOTTOM -> height - y;
        };
    }
    void drag(double x, double y) {
        if (resizing == null) return;
        resizing.requested = (int)Math.round(pointerSize(resizing, x, y) - grab);
        layout(width, height);
        resizing.requested = resizing.extent();
    }
    private int size(Edge edge) {
        Shelf s = byEdge.get(edge);
        if (!s.open) return 0;
        int preferred = s.vertical() ? GRIP + provider.preferredWidth(width) : 11 + 20 + CELL * 3;
        int limit = s.vertical() ? (width - 112) / 2 : (height - HUD_SPACE - 20) / 2;
        int min = s.vertical() ? 96 : 65;
        return Math.max(min, Math.min(limit, s.requested == 0 ? preferred : s.requested));
    }
    private void layout(int w, int h) {
        width = w;
        height = h;
        int left = size(Edge.LEFT), right = size(Edge.RIGHT), top = size(Edge.TOP), bottom = size(Edge.BOTTOM);
        int middle = w - left - right;
        int center = left + middle / 2;
        search = null;
        for (Shelf s : byEdge.values()) {
            s.handle = switch (s.edge) {
                // Outside the shelf, so the toggle never shares a hit target with paging or resizing.
                case LEFT -> new Box(left, s.open ? TAB_Y : leftY, BUTTON, BUTTON);
                case RIGHT -> new Box(w - right - BUTTON, TAB_Y, BUTTON, BUTTON);
                case TOP -> new Box(center - 8, 3, BUTTON, BUTTON);
                case BOTTOM -> new Box(center - 8, h - HUD_SPACE - (bottom > 0 ? bottom - 8 : 19), BUTTON, BUTTON);
            };
            if (!s.open) continue;
            Box body = switch (s.edge) {
                case LEFT -> new Box(0, 0, left, h);
                case RIGHT -> new Box(w - right, 0, right, h);
                case TOP -> new Box(left + BUTTON, 0, middle - 2 * BUTTON, top);
                case BOTTOM -> new Box(left, h - HUD_SPACE - bottom, middle, bottom);
            };
            // Anchor the gesture to its original item across all intermediate column counts.
            s.layout(body, provider, s == index(), s == resizing ? resizeAnchor : s.page * s.capacity());
            if (s.edge == Edge.RIGHT) search = s.chrome.search();
        }
    }
}
