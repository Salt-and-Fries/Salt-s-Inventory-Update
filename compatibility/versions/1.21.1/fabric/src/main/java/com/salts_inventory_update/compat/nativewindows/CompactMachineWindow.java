package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.compat.client.WindowHeaderButtons;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The publisher's return arrow exists only when opened from the room preview. */
final class CompactMachineWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final ResourceLocation FRAME = ResourceLocation.fromNamespaceAndPath(
            CompactMachineRooms.MOD, "textures/gui/psd_screen_9slice.png");
    private static final DesktopWindowSurface SURFACE = new DesktopWindowSurface(DesktopSurfaceMode.SALT,
            new DesktopInsets(7, 17, 7, 7), true, List.of(), DesktopViewportPolicy.CLAMP);

    static void install() {
        if (!DesktopEnvironment.isModLoaded(CompactMachineRooms.MOD)) return;
        DesktopClientApi.onClientStarted(client -> CompactMachineRooms.bind());
        NativeWindowPolish.installTemplate(CompactMachineRooms.MOD, CompactMachineRooms.MENU, CompactMachineWindow::new);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        // The provider uses an untranslated ID. Match the actual screen label.
        return Component.translatableWithFallback("compactmachines.ui.room_upgrades", "Room Upgrades");
    }

    @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return SURFACE;
    }

    @Override public DesktopWindowDecoration<AbstractContainerMenu, Void> decoration(
            DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return this::paint;
    }

    private void paint(DesktopRenderContext<AbstractContainerMenu, Void> context, List<DesktopControlState> controls) {
        int width = context.windowWidth(), height = context.windowHeight();
        int x = context.windowX(), y = context.windowY();
        // The original screen writes the texture's RGB directly. Its 52% alpha
        // center needs a matching backing when drawn on the blended desktop.
        context.fill(x + 2, y + 2, x + width - 2, y + height - 2, 0xff639bff);
        // The original 32px panel uses 4px fixed edges and a flexible center.
        for (int row = 0; row < 3; row++) {
            int v = row == 0 ? 0 : row == 1 ? 4 : 28;
            int top = row == 0 ? 0 : row == 1 ? 4 : height - 4;
            for (int column = 0; column < 3; column++) {
                int u = column == 0 ? 0 : column == 1 ? 4 : 28;
                int left = column == 0 ? 0 : column == 1 ? 4 : width - 4;
                context.texture(FRAME, x + left, y + top, u, v,
                        column == 1 ? width - 8 : 4, row == 1 ? height - 8 : 4,
                        column == 1 ? 24 : 4, row == 1 ? 24 : 4, 32, 32);
            }
        }
        int right = x + width - 8;
        for (var state : controls)
            if (state.control() != DesktopWindowControl.RESIZE_GRIP) right = Math.min(right, state.bounds().x() - 3);
        context.text(context.trimToWidth(title(context).getString(), Math.max(0, right - x - 8)),
                x + 8, y + 6, 0xffffffff, false);
        WindowHeaderButtons.draw(context, controls);
    }

    @Override public void renderNativeUnderlay(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        // The native capture already contains the panel behind all nine cells.
        // Compositing that RGB over a second blue panel turns the strip cyan.
        int strip = 9 * 18;
        int left = context.contentX() + (context.contentWidth() - strip) / 2;
        int top = context.contentY();
        context.fill(left, top, left + strip, top + 18, 0xff000000);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var view = context.nativeView();
        var slots = view.slotBounds(0, 1, 2, 3, 4, 5, 6, 7, 8).orElseThrow();
        var layout = DesktopNativeLayout.builder();
        for (var control : view.widgets()) {
            var b = control.bounds();
            if (control.visible() && b.x() < 0 && b.width() == 8 && b.height() == 12) {
                layout.exterior("preview", b, b.x(), b.y());
                break;
            }
        }
        return NativeBatchLayouts.center(layout.keep("upgrades", slots, 0, 0).build(),
                context.fontWidth(title(context)) + 30);
    }

    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> context, MouseButtonEvent event,
                                          boolean twice) {
        if (!(context instanceof DesktopNativeContext<?, ?> nativeContext)) return false;
        var point = nativeContext.nativeSourceAt(event.x(), event.y()).orElse(null);
        if (point == null || point.x() >= 0) return false;
        if (event.button() == 0 && context.carriedStack().isEmpty()
                && context.sendPayload(CompactMachineRooms.BACK, new byte[0])) context.windowHandle().close();
        return true;
    }
}
