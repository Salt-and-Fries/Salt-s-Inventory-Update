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
    private boolean creative, visible, dragging, hovered;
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

    private boolean position(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!visible || host == null || player != c.minecraft().player) return false;
        try {
            var box = bindings.bounds(host);
            int x = box.getX() - INSET, y = box.getY() - INSET;
            dx = c.windowX() - INSET + (x >= 88 ? c.windowWidth() - 176 : 0);
            dy = c.windowY() - INSET + (y >= 83 ? c.windowHeight() - 166 : 0);
            int localX = box.getX() + dx - c.windowX();
            int localY = box.getY() + dy - c.windowY();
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
        hovered = !dragging && cell(c.mouseX(), c.mouseY());
        if (hovered) c.slotHighlight(x(), y());
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!occludes(c, x, y)) return false;
        if (!dragging && cell(x, y) && host.slot().hasItem()) c.tooltip(host.slot().getItem(), x, y);
        return true;
    }

    protected final boolean click(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        if (button < 0 || button > 1 || !occludes(c, x, y)) return false;
        try {
            boolean inCell = cell(x, y);
            var carried = c.carriedStack();
            if (inCell && !carried.isEmpty()) {
                if (bindings.canDelete(carried)) send(c, TrashActions.command(button == 0 ? TrashActions.STORE : TrashActions.STORE_ONE, -1));
                return true;
            }
            if (inCell && host.slot().hasItem()) {
                send(c, TrashActions.command(button == 0 ? TrashActions.UNDO : TrashActions.UNDO_ONE, -1));
                return true;
            }
            if (button == 0 && carried.isEmpty()) dragging = bindings.update(host, (int) x - dx, (int) y - dy, true);
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use native TrashSlot", failure);
        }
    }

    protected final boolean move(double x, double y, boolean down) {
        if (!dragging) return false;
        try {
            dragging = bindings.update(host, (int) x - dx, (int) y - dy, down);
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot move native TrashSlot", failure);
        }
    }

    protected final boolean shortcut(DesktopInputContext<AbstractContainerMenu, Void> c, int slotId,
                                     boolean mouse, Object input, int code, int scan, int modifiers) {
        if (player == null || player != c.minecraft().player || dragging || !c.carriedStack().isEmpty()) return false;
        try {
            var key = bindings.shortcut(mouse, input, code, scan, modifiers);
            if (key == TrashBindings.Shortcut.NONE) return false;
            if (key == TrashBindings.Shortcut.TOGGLE || key == TrashBindings.Shortcut.LOCK) {
                if (host == null) return false;
                bindings.toggle(host, key == TrashBindings.Shortcut.TOGGLE);
                tick(c);
                return true;
            }
            if (!visible && !bindings.keys(creative)) return false;
            if (slotId < 0 || slotId >= player.inventoryMenu.slots.size()) {
                if (!visible || !hovered || !host.slot().hasItem()) return false;
                return send(c, TrashActions.command(TrashActions.EMPTY, -1));
            }
            var slot = player.inventoryMenu.getSlot(slotId);
            if (!slot.hasItem() || slot.container != player.getInventory() || !slot.mayPickup(player)
                    || DesktopItemSources.isSlotLocked(player, slot) || !bindings.canDelete(slot.getItem())) return false;
            return send(c, TrashActions.command(key == TrashBindings.Shortcut.DELETE_ALL
                ? TrashActions.DELETE_ALL : TrashActions.DELETE, slotId));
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
    }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
}
