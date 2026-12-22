package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Fancy Tab Sections owns the category, order, collapsed state, artwork, sounds and index preference.
 * Only the geometry and scrolling belong to this creative window. Never create an ItemPickerMenu here:
 * a second creative screen would take over the player's active container and carried stack. */
abstract class FancySections implements DesktopBuiltinAttachment {
    private static final int PANEL_X = -26, PANEL_Y = 4, STEP = 20;
    private static final int ROW_HEIGHT = 18, WIDTH = 9 * ROW_HEIGHT;
    private static final int NONE = -2, INDEX_TOGGLE = -1;

    enum Art {
        COLLAPSED("collapse_button/collapsed_button"),
        COLLAPSED_HOVER("collapse_button/collapsed_button_highlight"),
        EXPANDED("collapse_button/expanded_button"),
        EXPANDED_HOVER("collapse_button/expanded_button_highlight"),
        START("index_panel/slot_border_top"), END("index_panel/slot_border_bottom"),
        MIDDLE("index_panel/slot_border"), OPEN("index_panel/toggle_expanded"),
        CLOSED("index_panel/toggle_collapsed");

        final String path;
        Art(String path) { this.path = "textures/gui/" + path + ".png"; }
    }

    protected abstract void draw(DesktopRenderContext<AbstractContainerMenu, Void> c, Art art,
                                 int x, int y, int size, int source);

    private record Header(Object section, int row, boolean collapsible, boolean collapsed, Component title,
                          ItemStack icon) { }

    static final class Bindings {
        private final Method sections, row, collapsed, collapsible, icon, title, id, render;
        private final Method collapse, expand, toggle, apply, get, set, save;
        private final Object index;

        static Bindings bind(Class<?> graphics) {
            try {
                return new Bindings(graphics);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Fancy Tab Sections release", failure);
            }
        }

        private Bindings(Class<?> graphics) throws ReflectiveOperationException {
            var section = type("Section.Section");
            var actions = type("FTSInternal");
            sections = type("FancyTabSections").getMethod("getSections", CreativeModeTab.class);
            row = actions.getMethod("getRowForSection", section);
            collapsed = actions.getMethod("isCollapsed", section);
            collapse = actions.getMethod("collapse", section, boolean.class);
            expand = actions.getMethod("expand", section, boolean.class);
            toggle = actions.getMethod("toggle", section);
            apply = actions.getMethod("applyItems", CreativeModeTab.class);
            collapsible = section.getMethod("collapsible");
            icon = section.getMethod("icon");
            title = section.getMethod("title");
            id = section.getMethod("id");
            render = section.getMethod("render", graphics, Font.class, int.class, int.class);
            index = type("FTSConfig").getField("INDEX_EXPANDED").get(null);
            get = index.getClass().getMethod("get");
            set = index.getClass().getMethod("set", Object.class);
            save = index.getClass().getMethod("save");
        }

        private static Class<?> type(String name) throws ClassNotFoundException {
            return Class.forName("net.mcexpanded.fancytabsections." + name, false, FancySections.class.getClassLoader());
        }

        private List<Header> headers(CreativeModeTab tab) {
            try {
                var entries = (List<?>) sections.invoke(null, tab);
                if (entries.isEmpty()) return List.of();
                var result = new ArrayList<Header>(entries.size());
                for (var section : entries) {
                    int offset = (int) row.invoke(null, section);
                    if (offset < 0) continue;
                    var label = (Component) title.invoke(section);
                    if (label == null || label.getString().isBlank()) {
                        String key = id.invoke(section).toString();
                        label = Component.translatableWithFallback("section." + key.replace(':', '.'), key);
                    }
                    result.add(new Header(section, offset, (boolean) collapsible.invoke(section),
                        (boolean) collapsed.invoke(null, section), label, (ItemStack) icon.invoke(section)));
                }
                return List.copyOf(result);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read creative sections", failure);
            }
        }

        private void change(CreativeModeTab tab, List<Header> headers, Header clicked, boolean all) {
            try {
                if (all) {
                    var action = clicked.collapsed() ? expand : collapse;
                    for (var entry : headers) if (entry.collapsible())
                        action.invoke(null, entry.section(), entry == clicked);
                } else toggle.invoke(null, clicked.section());
                apply.invoke(null, tab);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot update creative sections", failure);
            }
        }

        private boolean expanded() {
            try {
                return (boolean) get.invoke(index);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read creative index setting", failure);
            }
        }

        private void toggleIndex() {
            try {
                set.invoke(index, !expanded());
                save.invoke(index);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot save creative index setting", failure);
            }
        }
    }

    private final Bindings bindings;
    private CreativeModeTab category;
    private Collection<ItemStack> contents;
    private List<Header> headers = List.of();
    private List<DesktopWindowRegion> panel = List.of();
    private int offset, visible;
    private int from, to, last;
    private long started;

    FancySections(Bindings bindings) { this.bindings = bindings; }

    // FTS replaces the display collection when the category is rebuilt or a section toggles.
    // Resolve the potentially expensive section rows and icons once per such change.
    private DesktopCreativeGrid current(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var grid = c.creativeGrid();
        var tab = grid == null || grid.columns() != 9 ? null : grid.tab();
        var items = tab == null ? null : tab.getDisplayItems();
        if (category != tab || contents != items) {
            started = 0;
            if (category != tab) offset = 0;
            category = tab;
            contents = items;
            headers = tab == null ? List.of() : bindings.headers(tab);
            layout(c);
        }
        return headers.isEmpty() ? null : grid;
    }

    private void layout(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        int rows = headers.isEmpty() || !bindings.expanded() ? 0 :
            Math.min(headers.size(), Math.max(1, (c.windowHeight() - 12) / STEP - 1));
        offset = Math.min(offset, headers.size() - rows);
        if (headers.isEmpty()) panel = List.of();
        else if (visible != rows || panel.isEmpty())
            panel = List.of(DesktopWindowRegion.visualAndInteractive(PANEL_X, PANEL_Y, 24, 24 + rows * STEP)
                .withRole(DesktopHitRole.CONTROL));
        visible = rows;
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        category = null;
        contents = null;
        headers = List.of();
        panel = List.of();
        started = 0;
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var grid = current(c);
        if (grid == null) return;
        layout(c);
        if (started == 0) return;
        if (grid.firstRow() != last) {
            started = 0; // manual scroll or a drag overrode the animated jump
            return;
        }
        last = interpolate(from, to, System.nanoTime() - started);
        if (!c.scrollCreativeGrid(grid.tab(), last) || last == to) started = 0;
    }

    static int interpolate(int from, int to, long elapsedNanos) {
        double remaining = 1.0 - Math.min(1.0, elapsedNanos / 250_000_000.0);
        return (int) Math.round(to + (from - to) * remaining * remaining * remaining);
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        current(c);
        return panel;
    }

    private int indexAt(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        int left = c.windowX() + PANEL_X, top = c.windowY() + PANEL_Y;
        if (x < left + 3 || x >= left + 21 || y < top + 3) return NONE;
        double relative = y - top - 3;
        int row = (int) (relative / STEP);
        if (row > visible || relative % STEP >= 18) return NONE;
        return row == 0 ? INDEX_TOGGLE : offset + row - 1;
    }

    private Header bannerAt(DesktopCreativeGrid grid, double x, double y) {
        double relative = y - grid.y() + 1;
        if (x < grid.x() - 1 || x >= grid.x() - 1 + WIDTH || relative < 0 ||
            relative >= grid.visibleRows() * ROW_HEIGHT) return null;
        int row = grid.firstRow() + (int) (relative / ROW_HEIGHT);
        for (var header : headers) if (header.row() == row) return header;
        return null;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        var grid = current(c);
        return grid != null && (panel.get(0).contains(c.windowX(), c.windowY(), x, y) || bannerAt(grid, x, y) != null);
    }

    @Override public boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu, Void> c,
                                            double x, double y, double dx, double dy) {
        if (current(c) == null || visible == 0 || !panel.get(0).contains(c.windowX(), c.windowY(), x, y)) return false;
        offset = Math.max(0, Math.min(headers.size() - visible, offset - (int) Math.signum(dy)));
        return true;
    }

    protected final boolean click(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        var grid = current(c);
        if (grid == null || button != 0) return false;
        int index = indexAt(c, x, y);
        if (index == INDEX_TOGGLE) {
            bindings.toggleIndex();
            offset = 0;
            layout(c);
            return true;
        }
        if (index >= 0) {
            last = from = grid.firstRow();
            to = Math.min(grid.maxScrollRow(), headers.get(index).row());
            started = System.nanoTime();
            return true;
        }
        var header = bannerAt(grid, x, y);
        if (header == null) return false;
        if (header.collapsible() && x >= grid.x() + 142 && c.carriedStack().isEmpty()) {
            bindings.change(grid.tab(), headers, header, c.shiftDown());
            c.scrollCreativeGrid(grid.tab(), grid.firstRow());
            current(c);
        }
        return true;
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        var grid = current(c);
        if (grid == null) return;
        int left = grid.x() - 1, top = grid.y() - 1;
        var hover = bannerAt(grid, c.mouseX(), c.mouseY());
        boolean highlight = hover != null && hover.collapsible() && c.mouseX() >= left + 143 && c.carriedStack().isEmpty();
        boolean all = highlight && c instanceof DesktopInputContext<?, ?> input && input.shiftDown();
        for (var header : headers) {
            int row = header.row() - grid.firstRow();
            if (row < 0 || row >= grid.visibleRows()) continue;
            int y = top + row * ROW_HEIGHT;
            c.withClip(left, y, WIDTH, ROW_HEIGHT, () -> {
                try {
                    bindings.render.invoke(header.section(), c.nativeGraphics(), c.minecraft().font, left, y);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot render creative section", failure);
                }
                if (header.collapsible()) {
                    boolean active = all || highlight && hover == header;
                    var art = header.collapsed() ? (active ? Art.COLLAPSED_HOVER : Art.COLLAPSED)
                        : (active ? Art.EXPANDED_HOVER : Art.EXPANDED);
                    draw(c, art, left + 145, y, 16, 16);
                }
            });
        }

        // Place the native index switch above its entries, clear of the SIU title and tab-page arrows.
        int selected = indexAt(c, c.mouseX(), c.mouseY());
        int x = c.windowX() + PANEL_X;
        for (int row = 0; row <= visible; row++) {
            int y = c.windowY() + PANEL_Y + row * STEP;
            var frame = row == 0 ? Art.START : row == visible ? Art.END : Art.MIDDLE;
            draw(c, frame, x, y, 24, 24);
            if (visible == 0) c.withClip(x, y + 21, 24, 3, () -> draw(c, Art.END, x, y, 24, 24));
            int index = row == 0 ? INDEX_TOGGLE : offset + row - 1;
            if (selected == index) c.fill(x + 4, y + 4, x + 20, y + 20, 0x60ffffff);
            if (row == 0) draw(c, visible > 0 ? Art.OPEN : Art.CLOSED, x + 8, y + 8, 8, 16);
            else c.item(headers.get(index).icon(), x + 4, y + 4);
        }
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (current(c) == null) return false;
        int index = indexAt(c, x, y);
        if (index == NONE) return false;
        c.tooltip(index == INDEX_TOGGLE ? Component.translatable("fancytabsections.configuration.index_expanded")
            : headers.get(index).title(), x, y);
        return true;
    }
}
