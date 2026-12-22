package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** TrashSlot's own movable tab, anchored to the detached player inventory. */
abstract class TrashSlotPanel implements DesktopBuiltinAttachment {
    // Client-thread geometry only. A moved tab may claim the theme button's default rectangle.
    private static final WeakHashMap<DesktopWindowHandle, DesktopWindowRegion> LOCATIONS = new WeakHashMap<>();
    static DesktopWindowRegion location(DesktopWindowHandle owner) { return LOCATIONS.get(owner); }
    private DesktopWindowHandle owner;

    // Keep the native inventory size so moving a desktop window never writes its dimensions into
    // the user's vanilla settings. The inset leaves room for snaps on all four sides.
    static final int INSET = 256;
    private static final class Geometry extends InventoryScreen {
        Geometry(LocalPlayer player) {
            super(player);
            leftPos = topPos = INSET;
            width = 176 + 2 * INSET;
            height = 166 + 2 * INSET;
        }
    }

    private final TrashBindings bindings;
    private LocalPlayer player;
    private TrashBindings.Host host;
    private TrashBindings.Hint hint;
    private boolean creative, visible, hovered;
    private Drag drag;
    private int dx, dy;
    private List<DesktopWindowRegion> regions = List.of();

    TrashSlotPanel(TrashBindings bindings) { this.bindings = bindings; }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        try {
            var current = c.minecraft().player;
            if (!c.visible() || c.companion() || current == null || current.isSpectator() || !bindings.installed()) {
                clear();
                return;
            }
            if (current != player || current.isCreative() != creative) {
                clear();
                player = current;
                creative = player.isCreative();
                if (!creative) host = bindings.create(new InventoryScreen(player), new Geometry(player));
                if (host != null && !bindings.enabled(host)) hint = bindings.hint("toggleOn");
            }
            if (hint != null && System.currentTimeMillis() >= hint.expires()) {
                bindings.complete(hint);
                hint = null;
            }
            visible = bindings.enabled(host);
            if (visible) position(c);
            else {
                cancelPointer(c);
                hide();
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot initialize native TrashSlot", failure);
        }
    }

    // Keep the native edge and outside distances exactly. Scale the available travel between
    // edges so dragging along the shorter inventory side has no discontinuity at its midpoint.
    static int project(int start, int extent, int from, int to) {
        if (start <= 0) return start;
        if (start + extent >= from) return start + to - from;
        return Math.round((float) start * Math.max(0, to - extent) / (from - extent));
    }

    private record Drag(int ownerX, int ownerY, int width, int height, int offX, int offY, int w, int h) {
        int nativeX(int x) { return INSET + offX + project(x - ownerX - offX, w, width, 176); }
        int nativeY(int y) { return INSET + offY + project(y - ownerY - offY, h, height, 166); }
    }

    private boolean position(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!visible || host == null || player != c.minecraft().player) return false;
        try {
            var box = bindings.bounds(host);
            int x = box.getX() - INSET, y = box.getY() - INSET;
            int localX = project(x, box.getWidth(), 176, c.windowWidth());
            int localY = project(y, box.getHeight(), 166, c.windowHeight());
            dx = c.windowX() + localX - box.getX();
            dy = c.windowY() + localY - box.getY();
            if (regions.isEmpty() || regions.get(0).x() != localX || regions.get(0).y() != localY
                    || regions.get(0).width() != box.getWidth() || regions.get(0).height() != box.getHeight()) {
                regions = List.of(DesktopWindowRegion.visualAndInteractive(localX, localY,
                    box.getWidth(), box.getHeight()).withRole(DesktopHitRole.CONTROL));
                owner = c.windowHandle();
                LOCATIONS.put(owner, regions.get(0));
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot position native TrashSlot", failure);
        }
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return position(c) ? regions : List.of();
    }

    private int x() { return dx + INSET + host.slot().x; }
    private int y() { return dy + INSET + host.slot().y; }
    private boolean cell(double x, double y) { return x >= x() && y >= y() && x < x() + 16 && y < y() + 16; }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return position(c) && regions.get(0).contains(c.windowX(), c.windowY(), x, y);
    }

    protected abstract void emptyIcon(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y);
    protected abstract boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] payload);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        hovered = false;
        if (hint != null) {
            // Match the native centered hint above its owner, including when the slot is disabled.
            c.tooltip(hint.text(), c.windowX() + (c.windowWidth() - c.fontWidth(hint.text())) / 2 - 12,
                Math.max(16, c.windowY() - 8));
        }
        if (!position(c)) return;
        c.withTransform(dx, dy, 1f, () -> {
            try {
                bindings.draw(host, c.nativeGraphics());
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot draw native TrashSlot", failure);
            }
        });
        var item = host.slot().getItem();
        if (item.isEmpty()) emptyIcon(c, x(), y());
        else c.item(item, x(), y());
        hovered = drag == null && cell(c.mouseX(), c.mouseY());
        if (hovered) c.slotHighlight(x(), y());
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!occludes(c, x, y)) return false;
        if (drag == null && cell(x, y) && host.slot().hasItem()) c.tooltip(host.slot().getItem(), x, y);
        return true;
    }

    protected final boolean click(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        if (button < 0 || button > 1 || !occludes(c, x, y)) return false;
        try {
            boolean inCell = cell(x, y);
            var carried = c.carriedStack();
            if (inCell && !carried.isEmpty()) {
                if (bindings.canDelete(carried)) send(c, TrashActions.command(button == 0 ? TrashActions.STORE : TrashActions.STORE_ONE, -1));
                else hint = bindings.hint("deletionDenied");
                return true;
            }
            if (inCell && host.slot().hasItem()) {
                send(c, TrashActions.command(button == 0 ? TrashActions.UNDO : TrashActions.UNDO_ONE, -1));
                return true;
            }
            if (button == 0 && carried.isEmpty()) {
                if (bindings.update(host, (int) x - dx, (int) y - dy, true)) {
                    var region = regions.get(0);
                    drag = new Drag(c.windowX(), c.windowY(), c.windowWidth(), c.windowHeight(),
                        (int) x - c.windowX() - region.x(), (int) y - c.windowY() - region.y(),
                        region.width(), region.height());
                } else {
                    // A locked tab still records mouse-down. Balance it even without a captured drag.
                    bindings.update(host, (int) x - dx, (int) y - dy, false);
                }
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use native TrashSlot", failure);
        }
    }

    protected final boolean move(double x, double y, boolean down) {
        if (drag == null) return false;
        try {
            if (!bindings.update(host, drag.nativeX((int) x), drag.nativeY((int) y), down)) drag = null;
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot move native TrashSlot", failure);
        }
    }

    protected final boolean shortcut(DesktopInputContext<AbstractContainerMenu, Void> c, int slotId,
                                     boolean mouse, Object input, int code, int scan, int modifiers) {
        if (player == null || player != c.minecraft().player || drag != null || !c.carriedStack().isEmpty()) return false;
        try {
            var key = bindings.shortcut(mouse, input, code, scan, modifiers);
            if (key == TrashBindings.Shortcut.NONE) return false;
            if (key == TrashBindings.Shortcut.TOGGLE || key == TrashBindings.Shortcut.LOCK) {
                if (host == null) return false;
                hint = bindings.toggle(host, key == TrashBindings.Shortcut.TOGGLE);
                tick(c);
                return true;
            }
            if (!visible && !bindings.keys(creative)) return false;
            if (slotId < 0 || slotId >= player.inventoryMenu.slots.size()) {
                if (!visible || !hovered || !host.slot().hasItem()) return false;
                return send(c, TrashActions.command(TrashActions.EMPTY, -1));
            }
            var slot = player.inventoryMenu.getSlot(slotId);
            if (!slot.hasItem() || slot.container != player.getInventory() || !slot.mayPickup(player)) return false;
            if (DesktopItemSources.isSlotLocked(player, slot) || !bindings.canDelete(slot.getItem())) {
                hint = bindings.hint("deletionDenied");
                return true;
            }
            boolean sent = send(c, TrashActions.command(key == TrashBindings.Shortcut.DELETE_ALL
                ? TrashActions.DELETE_ALL : TrashActions.DELETE, slotId));
            if (sent && !visible) hint = bindings.hint("deletedWhileHidden");
            return sent;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot process TrashSlot shortcut", failure);
        }
    }

    @Override public void cancelPointer(DesktopWindowContext<AbstractContainerMenu, Void> c) { move(dx, dy, false); }
    private void hide() {
        if (owner != null) LOCATIONS.remove(owner);
        owner = null;
        regions = List.of();
        hovered = false;
    }
    private void clear() {
        move(dx, dy, false);
        hide();
        visible = false;
        player = null;
        host = null;
        hint = null;
    }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
}
