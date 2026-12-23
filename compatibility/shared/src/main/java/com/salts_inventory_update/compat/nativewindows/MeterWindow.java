package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Preserve the meter's connected controls, live graph, redstone tabs and help button. */
public final class MeterWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private final boolean monitor;

    private MeterWindow(boolean monitor) { this.monitor = monitor; }

    static void install() {
        NativeWindowPolish.installTemplate(MeterControls.MOD, MeterControls.MENU, () -> new MeterWindow(false));
        NativeWindowPolish.installTemplate(MeterControls.MOD, MeterControls.MONITOR, () -> new MeterWindow(true));
    }

    public static AbstractContainerMenu hosted(int id) {
        var type = NativeMenuSupport.type(MeterControls.MENU);
        return type == null ? null : DesktopClientApi.findHostedMenu(id, type);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> c) {
        var view = c.nativeView();
        if (monitor) return DesktopNativeLayout.builder()
                .keep("monitor", new DesktopWindowBounds(0, 0, 132, 24), 0, 0).build();
        var body = view.widgets().stream().filter(w -> w.id().equals("meter/panes"))
                .map(DesktopNativeView.Widget::bounds).findFirst().orElse(view.imageBounds());
        return DesktopNativeLayout.builder().keep("machine", body, 0, 0).scrollable(true).build();
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (!monitor) return;
        // MonitorScreen has no widgets or menu data. Repeat the original block's
        // own tooltip instead of presenting an empty inventory to the player.
        int x = c.contentX(), y = c.contentY();
        c.fill(x, y, x + 132, y + 24, 0xff00edb6);
        c.fill(x + 1, y + 1, x + 131, y + 23, 0xff171717);
        c.text("Work in progress!", x + 20, y + 8, 0xffffffff, false);
    }
}
