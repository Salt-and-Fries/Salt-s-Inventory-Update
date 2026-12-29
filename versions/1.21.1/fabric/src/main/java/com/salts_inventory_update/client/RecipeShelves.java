package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.Edge;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTab;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Screen-space surfaces. None participates in window placement, pinning or z-order. */
final class RecipeShelves {
    static final int CELL = 18, GRIP = 5, BUTTON = 16;
    static final int SEARCH_HEIGHT = 20;
    private static final int SEARCH_ROW = SEARCH_HEIGHT + 2;
    record Box(int x, int y, int width, int height) {
        boolean has(double px, double py) {
            return px >= x && py >= y && px < x + width && py < y + height;
        }
        int right() { return x + width; }
        int bottom() { return y + height; }
    }

    static final class Shelf {
        final Edge edge;
        final List<RecipeBrowserTab> tabs = new ArrayList<>();
        List<RecipeBrowserEntry> entries = List.of();
        boolean open;
        int requested, page, selected, tabStart, initialTab;
        String pinned = "";
        int gridX, gridY, cols, rows;
        Box body, handle, grip, prev, next, tabRow;
        Shelf(Edge edge) { this.edge = edge; }
        boolean vertical() { return edge == Edge.LEFT || edge == Edge.RIGHT; }
        int extent() { return vertical() ? body.width : body.height; }
        int capacity() { return cols * rows; }
        int pages() { return Math.max(1, Math.ceilDiv(entries.size(), capacity())); }
        void step(int delta) { page = Math.floorMod(page + delta, pages()); }
        int tabCount() { return Math.min(tabs.size() - tabStart, tabRow.width / CELL); }
        int tabAt(double x, double y) {
            if (!tabRow.has(x,y)) return -1;
            int index = ((int)x - tabRow.x) / CELL;
            return index < tabCount() ? index + tabStart : -1;
        }
        void select(int index) {
            selected = index;
            page = 0;
            tabStart = (index / (tabRow.width / CELL)) * (tabRow.width / CELL);
        }
        int indexAt(double x, double y) {
            if (x < gridX || y < gridY || x >= gridX + cols * CELL || y >= gridY + rows * CELL) return -1;
            int i = page * capacity() + ((int)y - gridY) / CELL * cols + ((int)x - gridX) / CELL;
            return i < entries.size() ? i : -1;
        }
        @Nullable RecipeBrowserEntry entryAt(double x, double y) {
            int index = indexAt(x, y);
            return index < 0 ? null : entries.get(index);
        }
        void layout(Box bounds, boolean search, boolean above) {
            int anchor = cols == 0 ? 0 : page * capacity();
            body = bounds;
            grip = switch (edge) {
                case LEFT -> new Box(body.right() - GRIP, 0, GRIP, body.height);
                case RIGHT -> new Box(body.x, 0, GRIP, body.height);
                case TOP -> new Box(body.x, body.bottom() - GRIP, body.width, GRIP);
                case BOTTOM -> new Box(body.x, body.y, body.width, GRIP);
            };
            int x = body.x + (edge == Edge.RIGHT ? GRIP : 0) + 3;
            int y = body.y + (edge == Edge.BOTTOM ? GRIP : 0) + 3;
            int width = body.width - (vertical() ? GRIP : 0) - 6;
            int height = body.height - (vertical() ? 0 : GRIP) - 6;
            int inset = vertical() ? BUTTON + 2 : 0;
            tabRow = new Box(x + (edge == Edge.LEFT ? inset : 0), y, width - inset, CELL);
            int header = vertical() ? 38 : 20;
            if (!vertical()) tabRow = new Box(x + 2, y, Math.max(CELL, width / 2 - 12), CELL);
            int navY = y + (vertical() ? 20 : 0);
            prev = new Box(vertical() ? x : x + width / 2 + 10, navY, BUTTON, BUTTON);
            next = new Box(x + width - BUTTON, navY, BUTTON, BUTTON);
            cols = Math.max(1, width / CELL);
            rows = Math.max(1, (height - header - (search ? SEARCH_ROW : 0)) / CELL);
            gridX = x + (width - cols * CELL) / 2;
            gridY = y + header + (search && above ? SEARCH_ROW : 0);
            page = Math.min(anchor / capacity(), pages() - 1);
            int fitting = tabRow.width / CELL;
            tabStart = (selected / fitting) * fitting;
        }
    }

    final EnumMap<Edge, Shelf> byEdge = new EnumMap<>(Edge.class);
    private RecipeBrowserAccess owner;
    private RecipeBrowserAccess.Shelves config;
    private int width, height, leftY = 4;
    private String filter;
    private int refreshTicks;
    private double grab;
    Shelf resizing;
    Box search, searchHandle, searchGrip;
    private int searchWidth = 162;
    boolean resizingSearch;
    boolean searchOpen, editing, suspended;
    int pressed = -1;

    RecipeShelves() {
        for (Edge edge : Edge.values()) byEdge.put(edge, new Shelf(edge));
    }

    Shelf index() { return byEdge.get(config.index()); }
    boolean active() {
        if (suspended) return false;
        if (searchOpen) return true;
        for (Shelf s : byEdge.values()) if (s.open) return true;
        return false;
    }
    void resetPointer() { resizing = null; resizingSearch = false; pressed = -1; editing = false; }
    void suspend() {
        resetPointer();
        suspended = active();
    }
    void resume() {
        if (!suspended) return;
        suspended = false;
        refresh();
    }
    void close() {
        resetPointer();
        suspended = false;
        searchOpen = false;
        if (config != null && config.centerSearch()) searchHandle = new Box(width / 2 - 8, height - 52 - BUTTON, BUTTON, BUTTON);
        for (Shelf s : byEdge.values()) {
            s.open = false;
            s.entries = List.of();
            s.page = 0;
            s.selected = s.initialTab;
            for (int i = 0; i < s.tabs.size(); i++) if (s.tabs.get(i).uid().equals(s.pinned)) s.selected = i;
        }
        search = null;
        searchGrip = null;
    }
    private String stateKey() { return "local:recipe-shelves:" + owner.source().id(); }

    void save(@Nullable String world) {
        if (owner == null) return;
        var tag = new net.minecraft.nbt.CompoundTag();
        for (Shelf shelf : byEdge.values()) {
            tag.putInt(shelf.edge.name(), shelf.requested);
            tag.putString(shelf.edge.name() + "_tab", shelf.pinned);
        }
        tag.putInt("searchWidth", searchWidth);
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
            loadTabs();
            var state = DesktopWindowStateStore.client().load(world, stateKey());
            var tag = state.isEmpty() ? new net.minecraft.nbt.CompoundTag()
                : state.get().localState(net.minecraft.nbt.TagParser::parseTag);
            searchWidth = tag.contains("searchWidth") ? tag.getInt("searchWidth") : 162;
            for (Shelf shelf : byEdge.values()) {
                shelf.initialTab = shelf.selected;
                shelf.requested = tag.getInt(shelf.edge.name());
                shelf.pinned = tag.getString(shelf.edge.name() + "_tab");
            }
            close();
            layout(w, h);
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
            byEdge.get(edge).tabs.add(tab);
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
        for (Shelf s : byEdge.values()) {
            s.entries = s.open && !s.tabs.isEmpty() ? owner.filteredEntries(s.tabs.get(s.selected)) : List.of();
            if (s.open) s.page = Math.min(s.page, s.pages() - 1);
        }
        refreshTicks = 10;
    }
    void invalidate() {
        if (owner == null) return;
        close();
        config = null;
        owner = null;
        for (Shelf s : byEdge.values()) s.tabs.clear();
        searchHandle = null;
    }
    void leftHandleY(int y) {
        if (leftY == y) return;
        leftY = y;
        Shelf left = byEdge.get(Edge.LEFT);
        if (!left.open && left.handle != null) left.handle = new Box(3, leftY, BUTTON, BUTTON);
    }
    void tick() {
        // Asynchronous filter results and native favorites can change without a keystroke.
        if (active() && --refreshTicks <= 0) refresh();
    }
    void toggle(Shelf s) {
        s.open = !s.open;
        if (s == index() && config.centerSearch()) searchOpen = s.open;
        editing = false;
        layout(width, height);
        refresh();
    }
    void toggleSearch() {
        searchOpen = !searchOpen;
        if (searchOpen && !index().open) toggle(index());
        editing = false;
        layout(width, height);
    }
    void focus() {
        if (!index().open) toggle(index());
        if (config.centerSearch() && !searchOpen) toggleSearch();
        editing = true;
    }
    @Nullable Shelf at(double x, double y) {
        for (Shelf s : byEdge.values()) {
            if (!s.tabs.isEmpty() && (s.handle.has(x,y) || s.open && s.body.has(x,y))) return s;
        }
        return null;
    }
    boolean covers(double x, double y) {
        if (suspended) return false;
        return at(x,y) != null || search != null && search.has(x,y) || searchHandle != null && searchHandle.has(x,y)
            || searchGrip != null && searchGrip.has(x,y);
    }
    void beginResize(Shelf s, double x, double y) {
        resizing = s;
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
    void beginSearchResize(double x) {
        grab = search.width + x * 2;
        resizingSearch = true;
    }
    void drag(double x, double y) {
        if (resizingSearch && search != null) {
            searchWidth = (int)Math.round(grab - x * 2);
            layout(width, height);
            searchWidth = search.width;
            return;
        }
        if (resizing == null) return;
        resizing.requested = (int)Math.round(pointerSize(resizing, x, y) - grab);
        layout(width, height);
        resizing.requested = resizing.extent();
    }
    private int size(Edge edge) {
        Shelf s = byEdge.get(edge);
        if (!s.open) return 0;
        int preferred = s.vertical() ? 11 + CELL * Math.clamp(width / (s == index() ? 100 : 150), 3, 12) : 11 + 20 + CELL * 3;
        int limit = s.vertical() ? (width - 144) / 2 : (height - (config.centerSearch() ? 78 : 20)) / 2;
        int minimum = !s.vertical() && !config.centerSearch() && s == index() ? 11 + 20 + CELL + SEARCH_ROW : 65;
        return Math.clamp(s.requested == 0 ? preferred : s.requested, minimum, Math.max(minimum, limit));
    }
    private void layout(int w, int h) {
        width = w;
        height = h;
        int left = size(Edge.LEFT), right = size(Edge.RIGHT), top = size(Edge.TOP), bottom = size(Edge.BOTTOM);
        int middle = w - left - right;
        int center = left + middle / 2;
        // The survival HUD occupies the bottom 49 GUI pixels. Leave the hotbar clickable.
        int baseline = h - 50;
        int footer = config.centerSearch() ? 50 + SEARCH_ROW : 0;
        searchHandle = config.centerSearch() ? new Box(center - 8, baseline - 18, BUTTON, BUTTON) : null;
        search = null;
        for (Shelf s : byEdge.values()) {
            s.handle = switch (s.edge) {
                case LEFT -> new Box(3, s.open ? 4 : leftY, BUTTON, BUTTON);
                case RIGHT -> new Box(w - 19, 4, BUTTON, BUTTON);
                case TOP -> new Box(center - 8, 3, BUTTON, BUTTON);
                case BOTTOM -> new Box(center - 8, h - footer - (bottom > 0 ? bottom - 8 : 19), BUTTON, BUTTON);
            };
            if (!s.open) continue;
            Box body = switch (s.edge) {
                case LEFT -> new Box(0, 0, left, h);
                case RIGHT -> new Box(w - right, 0, right, h);
                case TOP -> new Box(left, 0, middle, top);
                case BOTTOM -> new Box(left, h - footer - bottom, middle, bottom);
            };
            boolean inline = s == index() && !config.centerSearch();
            s.layout(body, inline, config.searchAbove());
            if (inline) {
                int y = config.searchAbove() ? s.gridY - SEARCH_ROW
                    : body.bottom() - 3 - SEARCH_HEIGHT - (s.edge == Edge.TOP ? GRIP : 0);
                search = new Box(s.gridX, y, s.cols * CELL, SEARCH_HEIGHT);
            }
        }
        searchGrip = null;
        if (searchOpen) {
            int field = Math.clamp(searchWidth, 72, Math.max(72, middle - 40));
            search = new Box(center - (field + 18) / 2, baseline - SEARCH_HEIGHT, field, SEARCH_HEIGHT);
            searchHandle = new Box(search.right() + 2, baseline - 18, BUTTON, BUTTON);
            searchGrip = new Box(search.x() - 7, search.y(), 7, SEARCH_HEIGHT);
        }
    }
}
