package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.client.desktop.DesktopHitRole;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopPopup;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import com.salts_inventory_update.compat.enderio.mixin.PickerAccess;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/** EnderCore's chooser is normally a second full screen, anchored in the
 * original container's coordinates. Keep its real options and setters on
 * the owning desktop session, including when the window is off center. */
public final class PickerPopup {
    static final String ID = "enderio-option";
    private AbstractWidget picker;
    private int dx, dy, originX, originY;
    private List<DesktopPopup> popups = List.of();

    List<DesktopPopup> popups() { return popups; }

    boolean dismiss(String id) {
        if (picker == null || !ID.equals(id)) return false;
        picker = null;
        popups = List.of();
        return true;
    }

    // Container screens can consume the wheel before dispatching to children.
    // Let the hovered picker own it while the desktop session is in scope.
    public boolean scroll(AbstractContainerScreen<?> screen, DesktopNativeContext<?, ?> context,
                          double x, double y, double horizontal, double vertical) {
        if (picker != null) return true;
        var source = context.nativeSourceAt(x, y).orElse(null);
        if (source == null || source.regionId().equals("io")) return false;
        double nx = screen.getGuiLeft() + source.x(), ny = screen.getGuiTop() + source.y();
        for (var child : screen.children()) {
            if (child instanceof AbstractWidget widget && widget instanceof PickerAccess
                    && widget.isActive() && widget.isMouseOver(nx, ny))
                return PickerActions.scroll(widget, nx, ny, horizontal, vertical);
        }
        return false;
    }

    public boolean press(AbstractContainerScreen<?> screen, DesktopNativeContext<?, ?> context,
                         double x, double y, int button) {
        if (picker != null) {
            if (!screen.children().contains(picker)) return dismiss(ID);
            if (button == 0) {
                var access = (PickerAccess) picker;
                for (var option : access.siu$icons().entrySet()) {
                    if (option.getValue().isMouseOver(x - dx, y - dy)) {
                        PickerActions.choose(access, (Enum<?>) option.getKey());
                        break;
                    }
                }
            }
            return true;
        }
        if (button != 0 && button != 1) return false;
        var source = context.nativeSourceAt(x, y).orElse(null);
        if (source == null || source.regionId().equals("io")) return false;
        if (PickerActions.handle(screen, context, source, button)) return true;
        double nativeX = screen.getGuiLeft() + source.x();
        double nativeY = screen.getGuiTop() + source.y();
        for (var child : screen.children()) {
            if (!(child instanceof AbstractWidget widget) || !(widget instanceof PickerAccess access) || !widget.isActive()
                    || !widget.isMouseOver(nativeX, nativeY)) continue;
            if (access.siu$icons().isEmpty()) return false;
            PickerActions.advance(access, button == 0);
            picker = widget;
            anchor(context, (int) Math.round(x - nativeX), (int) Math.round(y - nativeY));
            return true;
        }
        return false;
    }

    private void anchor(DesktopWindowContext<?, ?> context, int offsetX, int offsetY) {
        int left = Integer.MAX_VALUE, top = Integer.MAX_VALUE, right = Integer.MIN_VALUE, bottom = Integer.MIN_VALUE;
        for (var icon : ((PickerAccess) picker).siu$icons().values()) {
            left = Math.min(left, icon.getX() - 6);
            top = Math.min(top, icon.getY() - 6);
            right = Math.max(right, icon.getX() + icon.getWidth() + 6);
            bottom = Math.max(bottom, icon.getY() + icon.getHeight() + 6);
        }
        var viewport = context.minecraft().getWindow();
        int width = right - left, height = bottom - top;
        int x = Math.max(0, Math.min(left + offsetX, viewport.getGuiScaledWidth() - width));
        int y = top + offsetY;
        if (y + height > viewport.getGuiScaledHeight()) y = Math.max(0, picker.getY() + offsetY - height - 6);
        dx = x - left;
        dy = y - top;
        originX = context.windowX();
        originY = context.windowY();
        var area = new DesktopWindowRegion(x - originX, y - originY, width, height,
                true, true, false, DesktopHitRole.POPUP);
        popups = List.of(new DesktopPopup(ID, List.of(area), true, true, true, true));
    }

    void paint(DesktopRenderContext<?, ?> context) {
        if (picker == null) return;
        if (context.windowX() != originX || context.windowY() != originY) {
            dismiss(ID);
            return;
        }
        var area = popups.get(0).regions().get(0);
        int x = area.x() + originX, y = area.y() + originY;
        int right = x + area.width(), bottom = y + area.height();
        context.fill(x, y, right, bottom, 0xFF8B8B8B);
        context.fill(x, y, right - 1, bottom - 1, 0xFF373737);
        context.fill(x + 1, y + 1, right, bottom, 0xFFFFFFFF);
        context.fill(x + 1, y + 1, right - 1, bottom - 1, 0xFF8B8B8B);
        context.withTransform(dx, dy, 1, () -> {
            for (var icon : ((PickerAccess) picker).siu$icons().values())
                PickerActions.paint(context, icon, context.mouseX() - dx, context.mouseY() - dy);
        });
    }
}
