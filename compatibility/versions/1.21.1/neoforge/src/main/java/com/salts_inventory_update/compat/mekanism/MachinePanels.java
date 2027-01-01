package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.window.GuiWindow;

/** One native window stack per machine. Mekanism owns every widget, virtual slot and close callback. */
public final class MachinePanels {
    private static final int GAP = 4;
    private final LinkedHashMap<GuiWindow, Panel> panels = new LinkedHashMap<>();
    private int nextId;

    private static final class Panel {
        final int id, nativeX, nativeY;
        final List<DesktopWindowBounds> parts = new ArrayList<>();
        DesktopWindowBounds bounds;
        double x, y;
        boolean dragged;

        Panel(int id, GuiWindow window) {
            this.id = id;
            nativeX = window.getRelativeX();
            nativeY = window.getRelativeY();
            bounds = bounds(window);
        }

        void measure(GuiWindow window) {
            parts.clear();
            parts.add(bounds(window));
            appendTabs(window, parts);
            bounds = DesktopNativeView.union(parts).orElseThrow();
        }
    }

    // Render the entire screen once. Reserve disjoint source rectangles for floating windows
    // so neither their pixels nor their virtual slots obscure the machine or one another.
    public void prepare(GuiMekanism<?> screen) {
        panels.keySet().retainAll(screen.getWindows());
        if (panels.isEmpty()) nextId = 0;
        if (screen.getWindows().isEmpty()) return;
        int edge = screen.getXSize();
        for (var child : screen.children()) {
            if (child instanceof GuiElement widget && widget.visible)
                edge = Math.max(edge, widget.getRelativeX() + widget.getWidth());
        }
        for (var it = screen.getWindowsDescendingIterator(); it.hasNext();) {
            var window = it.next();
            if (!panels.containsKey(window)) {
                panels.put(window, new Panel(nextId++, window));
                // The desktop forwards keys to the focused widget. The native tab that
                // opened the window would otherwise keep keyboard focus until a second click.
                screen.setFocused(window);
            }
        }
        for (var entry : panels.entrySet()) {
            var window = entry.getKey();
            if (!window.visible) continue;
            var panel = entry.getValue();
            panel.measure(window);
            int dx = edge + 2 * GAP - panel.bounds.x();
            if (dx != 0 || panel.bounds.y() != 0) {
                window.move(dx, -panel.bounds.y());
                panel.measure(window);
            }
            edge += 2 * GAP + panel.bounds.width();
        }
    }

    public void removing(GuiWindow window) {
        var panel = panels.remove(window);
        // GuiWindow.close() persists its coordinates after removeWindow(). Never save an
        // off-screen capture position in the player's standalone Mekanism settings.
        if (panel != null) window.move(panel.nativeX - window.getRelativeX(), panel.nativeY - window.getRelativeY());
    }

    public boolean drag(GuiWindow window, double dx, double dy) {
        var panel = panels.get(window);
        if (panel == null || !window.isDragging()) return false;
        panel.x += dx;
        panel.y += dy;
        panel.dragged = true;
        return true;
    }

    public List<DesktopNativeRegion> regions(GuiMekanism<?> screen, DesktopWindowContext<?, ?> owner,
                                             DesktopNativeLayout parent) {
        if (panels.isEmpty()) return List.of();
        int left = 0, right = owner.windowWidth();
        for (var r : parent.regions()) if (r.exterior()) {
            left = Math.min(left, r.x());
            right = Math.max(right, r.x() + r.source().width());
        }
        var occupied = new ArrayList<DesktopWindowBounds>();
        occupied.add(new DesktopWindowBounds(left, 0, right - left, owner.windowHeight()));
        // Opening order determines docking. Clicking a lower window changes only the paint order.
        panels.forEach((window, panel) -> {
            if (!window.visible) return;
            var box = place(owner, occupied, panel, panel.bounds.width(), panel.bounds.height());
            occupied.add(box);
        });
        var result = new ArrayList<DesktopNativeRegion>();
        for (var it = screen.getWindowsDescendingIterator(); it.hasNext();) {
            var window = it.next();
            if (!window.visible) continue;
            var panel = panels.get(window);
            var parts = panel.parts;
            var bounds = panel.bounds;
            for (int i = 0; i < parts.size(); i++) {
                var part = parts.get(i);
                String id = i == 0 ? "mek-window-" + panel.id : "mek-tab-" + panel.id + "-" + i;
                result.add(new DesktopNativeRegion(id, part, (int) Math.round(panel.x) + part.x() - bounds.x(),
                        (int) Math.round(panel.y) + part.y() - bounds.y(), true, parts.subList(0, i), true));
            }
        }
        return result;
    }

    private static DesktopWindowBounds place(DesktopWindowContext<?, ?> owner, List<DesktopWindowBounds> occupied,
                                              Panel panel, int width, int height) {
        int minX = -owner.windowX(), minY = -owner.windowY();
        int maxX = Math.max(minX, minX + owner.environment().viewportWidth() - width);
        int maxY = Math.max(minY, minY + owner.environment().viewportHeight() - height);
        if (panel.dragged) {
            panel.x = Math.clamp(panel.x, minX, maxX);
            panel.y = Math.clamp(panel.y, minY, maxY);
            return new DesktopWindowBounds((int) Math.round(panel.x), (int) Math.round(panel.y), width, height);
        }
        var frame = occupied.getFirst();
        int center = (owner.windowWidth() - width) / 2;
        var best = new DesktopWindowBounds(minX, minY, width, height);
        int score = Integer.MAX_VALUE;
        for (int[] target : new int[][] {{frame.x() - GAP - width, 0}, {frame.x() + frame.width() + GAP, 0},
                {center, -height - GAP}, {center, frame.height() + GAP}}) {
            int x = Math.clamp(target[0], minX, maxX), y = Math.clamp(target[1], minY, maxY);
            int overlap = 0;
            for (var b : occupied) {
                overlap += Math.max(0, Math.min(x + width, b.x() + b.width()) - Math.max(x, b.x()))
                        * Math.max(0, Math.min(y + height, b.y() + b.height()) - Math.max(y, b.y()));
            }
            if (overlap < score) {
                best = new DesktopWindowBounds(x, y, width, height);
                score = overlap;
                if (score == 0) break;
            }
        }
        panel.x = best.x();
        panel.y = best.y();
        return best;
    }

    // The transmission selectors protrude from the side configuration window. Preserve
    // their actual outlines so the empty space between tabs remains usable.
    private static void appendTabs(GuiElement parent, List<DesktopWindowBounds> parts) {
        for (var child : parent.children()) {
            if (!child.visible) continue;
            if (child.getWidth() > 0 && child.getHeight() > 0) {
                var b = bounds(child);
                if (parts.stream().noneMatch(other -> b.x() >= other.x() && b.y() >= other.y()
                        && b.x() + b.width() <= other.x() + other.width()
                        && b.y() + b.height() <= other.y() + other.height())) parts.add(b);
            }
            appendTabs(child, parts);
        }
    }

    private static DesktopWindowBounds bounds(GuiElement part) {
        return new DesktopWindowBounds(part.getRelativeX(), part.getRelativeY(), part.getWidth(), part.getHeight());
    }
}
