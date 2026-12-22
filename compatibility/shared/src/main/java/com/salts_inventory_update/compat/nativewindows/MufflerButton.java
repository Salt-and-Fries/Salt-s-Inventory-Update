package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** ESM's own button draws the icon and hover label and opens its native sound editor. */
abstract class MufflerButton implements DesktopBuiltinAttachment {
    private static final int SIZE = 11;
    private final MufflerBindings bindings;
    private final WaystoneBindings waystones;
    private MufflerBindings.Settings settings;
    private LocalPlayer player;
    private AbstractWidget widget;
    private boolean creative, dragging, aether;
    private int grabX, grabY;
    private DesktopWindowBounds reserved, location;

    MufflerButton(MufflerBindings bindings, WaystoneBindings waystones) {
        this.bindings = bindings;
        this.waystones = waystones;
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var current = c.minecraft().player;
        if (current == null || current.isSpectator() || !c.visible()) {
            clear();
            return;
        }
        boolean equipment = c.builtinSlotBounds(5).map(r -> r.x() - c.contentX() == 59).orElse(false);
        if (current != player || current.isCreative() != creative || equipment != aether) {
            clear();
            player = current;
            creative = current.isCreative();
            aether = equipment;
            settings = bindings.settings(creative);
        }
        if (!settings.enabled()) {
            clear();
            return;
        }
        if (widget == null) widget = bindings.create();
        if (dragging) return;
        reserved = null;
        if (waystones != null && waystones.enabledMode() != null) {
            var options = waystones.options(creative);
            reserved = WaystoneButton.placement(options.x(), options.y(), creative, aether);
        }
        location = placement(settings.left(), settings.top(), creative, aether, reserved);
        position(c);
    }

    // Keep the original survival (75,7). Creative (2,2) moves inside the preview,
    // between the Curios and Accessories controls. The Aether preview is 18px left.
    static DesktopWindowBounds placement(int x, int y, boolean creative, boolean aether,
                                         DesktopWindowBounds waystone) {
        int px = (int) Math.max(creative ? 38 : 26, Math.min(aether ? 64 : 84, (long) x + (creative ? 36 : 0)));
        int py = (int) Math.max(7, Math.min(49, (long) y + (creative ? 5 : 0)));
        if (py < 20) {
            if (px < 38) px = 38;
            else if (px > 52 && px < 75) px = aether || px < 64 ? 52 : 75;
        }
        if (aether) px -= 18;
        if (waystone != null && px < waystone.x() + waystone.width() && px + SIZE > waystone.x()
                && py < waystone.y() + waystone.height() && py + SIZE > waystone.y()) {
            if (aether) {
                px = 33;
                py = 7;
            } else {
                px = 75;
            }
        }
        return new DesktopWindowBounds(px, py, SIZE, SIZE);
    }

    private boolean position(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (widget == null || player != c.minecraft().player) return false;
        widget.setX(c.contentX() + location.x());
        widget.setY(c.contentY() + location.y());
        return true;
    }

    protected abstract void draw(AbstractWidget button, DesktopRenderContext<AbstractContainerMenu, Void> c);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (player == null) tick(c);
        if (position(c)) draw(widget, c);
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!position(c)) return List.of();
        return List.of(DesktopWindowRegion.interactive(widget.getX() - c.windowX(), widget.getY() - c.windowY(),
            SIZE, SIZE).withRole(DesktopHitRole.CONTROL));
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return position(c) && widget.isMouseOver(x, y);
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        // The native widget has already drawn its inline label above the portrait.
        return dragging || occludes(c, x, y);
    }

    protected final AbstractWidget press(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        if (dragging || !c.carriedStack().isEmpty() || !occludes(c, x, y)) return null;
        if (button == 1) {
            grabX = (int) x - widget.getX();
            grabY = (int) y - widget.getY();
            bindings.hold(widget, true);
            dragging = true;
        }
        return widget;
    }

    private int configuredX(int px) { return px + (aether ? 18 : 0) - (creative ? 36 : 0); }
    private int configuredY(int py) { return py - (creative ? 5 : 0); }

    protected final boolean drag(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        if (!dragging || button != 1) return false;
        location = placement(configuredX((int) x - c.contentX() - grabX),
            configuredY((int) y - c.contentY() - grabY), creative, aether, reserved);
        return position(c);
    }

    protected final boolean release(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        if (!drag(c, x, y, button)) return false;
        bindings.hold(widget, false);
        dragging = false;
        if (!location.equals(placement(settings.left(), settings.top(), creative, aether, reserved))) {
            bindings.save(creative, configuredX(location.x()), configuredY(location.y()));
        }
        return true;
    }

    @Override public void cancelPointer(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!dragging) return;
        bindings.hold(widget, false);
        dragging = false;
        tick(c);
    }

    private void clear() {
        if (dragging) bindings.hold(widget, false);
        dragging = false;
        widget = null;
        player = null;
        settings = null;
        reserved = null;
        location = null;
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
}
