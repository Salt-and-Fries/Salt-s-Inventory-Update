package com.salts_inventory_update.compat.thaumaturge;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class ThaumWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private final ThaumStation station;
    private final PressStock stock;
    private int visRight;

    private ThaumWindow(ThaumStation station) {
        this.station = station;
        this.stock = station == ThaumStation.GOLEM ? new PressStock() : null;
    }

    @Override public NativeScope enterNativeScope(AbstractContainerMenu menu) {
        return stock == null ? null : stock.enter(menu);
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (stock != null) stock.flush(context);
    }

    static void install() {
        for (var station : ThaumStation.values()) {
            NativeWindowPolish.installTemplate("thaumaturge", station.type.getId().toString(),
                    () -> new ThaumWindow(station));
        }
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        int span = station.width;
        if (station == ThaumStation.WORKBENCH) {
            // The publisher centers half-scale text at x=168. The discounted recipe
            // caption extends beyond the result frame, even in the default locale.
            int label = 0;
            for (var caption : VIS) label = Math.max(label, context.fontWidth(caption));
            visRight = Math.max(190, 168 + (label + 3) / 4 + 2);
            span = visRight - station.x;
        } else if (station == ThaumStation.ADVANCED) {
            for (var target : TARGETS) span = Math.max(span, 102 + context.fontWidth(target) + 3 - station.x);
        }
        var panel = new DesktopWindowBounds(station.x, station.y, span, station.height);
        int width = Math.max(panel.width(), context.fontWidth(context.originalTitle()) + 36);
        return DesktopNativeLayout.builder().canvas(width, panel.height())
                .keep("station", panel, (width - panel.width()) / 2, 0).build();
    }

    private static final Component[] TARGETS = {
        Component.translatable("gui.thaumaturge.turret.target.1"),
        Component.translatable("gui.thaumaturge.turret.target.2"),
        Component.translatable("gui.thaumaturge.turret.target.3"),
        Component.translatable("gui.thaumaturge.turret.target.4")
    };

    private static final Component[] VIS = {
        Component.translatable("gui.thaumaturge.arcane_workbench.vis_available", 999),
        Component.translatable("gui.thaumaturge.arcane_workbench.required_vis", 999),
        Component.translatable("gui.thaumaturge.arcane_workbench.required_vis_crude", 999),
        Component.translatable("gui.thaumaturge.arcane_workbench.required_vis_discount", 999, 99)
    };

    @Override public void renderNativeUnderlay(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        boolean turret = station == ThaumStation.ADVANCED;
        if (!turret && station != ThaumStation.WORKBENCH || !(context instanceof DesktopNativeContext<?, ?> nativeView)) return;
        int x = context.contentX(), y = context.contentY();
        int w = context.contentWidth(), h = context.contentHeight();
        int centerX = x + w / 2, centerY = y + h / 2;
        var center = nativeView.nativeSourceAt(centerX, centerY).orElse(null);
        if (center == null) return;
        // Native lettering expects the world's dark backdrop. Preserve the
        // original text and hover geometry, including when the template scrolls.
        int left = centerX - (int) center.x(), top = centerY - (int) center.y();
        int x1 = Math.max(x, left + (turret ? 87 : 142)), x2 = turret ? x + w : Math.min(x + w, left + visRight);
        int y1 = Math.max(y, top + (turret ? 10 : 35)), y2 = Math.min(y + h, top + (turret ? 66 : 53));
        if (x1 < x2 && y1 < y2) context.fill(x1, y1, x2, y2, 0xFF100D0C);
    }
}
