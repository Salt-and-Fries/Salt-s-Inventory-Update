package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * One FTB sidebar per player inventory. FTB owns the group layout, permissions,
 * command dispatch, notifications, edit mode and tooltip drawing. FTB's widget
 * positions itself in viewport coordinates, independent of the movable frame.
 */
abstract class FtbSidebar implements DesktopBuiltinAttachment {
    record Bindings(Constructor<? extends AbstractWidget> constructor, Method visible) {
        static Bindings bind(boolean relocated) {
            String root = "dev.ftb.mods.ftblibrary.";
            try {
                var client = Class.forName(root + (relocated ? "client." : "") + "FTBLibraryClient");
                var group = Class.forName(root + "sidebar.SidebarGroupGuiButton").asSubclass(AbstractWidget.class);
                return new Bindings(group.getConstructor(), client.getMethod("areButtonsVisible", Screen.class));
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unsupported FTB Library sidebar", e);
            }
        }
    }

    private final Bindings bindings;
    private LocalPlayer player;
    private InventoryScreen inventory;
    private DesktopWindowEnvironment environment;
    private AbstractWidget widget;
    private int pressed = -1;
    private boolean editing;
    private List<DesktopWindowRegion> area = List.of();

    FtbSidebar(Bindings bindings) { this.bindings = bindings; }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var current = c.minecraft().player;
        if (current == null || !c.visible()) {
            clear();
            return;
        }
        if (current != player || !c.environment().equals(environment)) {
            clear();
            player = current;
            environment = c.environment();
            // Only the vanilla inventory type predicate is needed. Never initialize
            // this screen or fire global screen events on the player's behalf.
            inventory = new InventoryScreen(current);
        }
        if (editing && !c.keyboardFocused()) resetWidget();
        try {
            if (!(boolean) bindings.visible().invoke(null, inventory)) {
                resetWidget();
            } else if (widget == null) {
                widget = bindings.constructor().newInstance();
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot initialize FTB inventory sidebar", failure);
        }
    }

    private void resetWidget() {
        widget = null;
        area = List.of();
        pressed = -1;
        editing = false;
    }

    private void clear() {
        resetWidget();
        player = null;
        inventory = null;
        environment = null;
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void cancelPointer(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        // A cancelled edit must never be converted into a native button release.
        if (pressed != -1) resetWidget();
    }

    protected abstract void draw(AbstractWidget group, DesktopRenderContext<AbstractContainerMenu, Void> c);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (player == null) tick(c);
        if (widget != null) draw(widget, c);
    }

    static DesktopWindowRegion bounds(int x, int y, int width, int height, int windowX, int windowY) {
        return new DesktopWindowRegion(x - windowX, y - windowY, width, height,
                true, true, false, DesktopHitRole.CONTROL);
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (widget == null || widget.getWidth() <= 0 || widget.getHeight() <= 0) return List.of();
        var old = area.isEmpty() ? null : area.get(0);
        if (old == null || old.x() + c.windowX() != widget.getX() || old.y() + c.windowY() != widget.getY()
                || old.width() != widget.getWidth() || old.height() != widget.getHeight()) {
            area = List.of(bounds(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight(),
                    c.windowX(), c.windowY()));
        }
        return area;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return widget != null && widget.isMouseOver(x, y);
    }

    protected final AbstractWidget press(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        if (!occludes(c, x, y)) {
            if (editing) resetWidget();
            return null;
        }
        if (pressed != -1 || !c.carriedStack().isEmpty()) return null;
        pressed = button;
        return widget;
    }

    protected final boolean accepted(boolean accepted) {
        if (!accepted) pressed = -1;
        else if (pressed == 1) editing = !editing;
        return accepted;
    }

    protected final AbstractWidget release(int button, double x, double y) {
        if (pressed != button) return null;
        pressed = -1;
        // FTB dispatches the last drawn hover target on release. A pointer
        // can leave the grid between two frames, before hover is refreshed.
        if (!widget.isMouseOver(x, y)) {
            if (editing) resetWidget();
            return null;
        }
        return widget;
    }
}
