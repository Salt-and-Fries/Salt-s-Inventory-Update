package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;

public record DimWindow(boolean tank) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    public static void initializeClient() {
        DimMenus.bind();
        NativeWindowPolish.installTemplate(DimMenus.MOD, DimMenus.CHEST, () -> new DimWindow(false));
        NativeWindowPolish.installTemplate(DimMenus.MOD, DimMenus.TANK, () -> new DimWindow(true));
        NativeWindowPolish.installTemplate(DimMenus.MOD, DimMenus.TABLET, () -> new DimWindow(false));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var viewport = context.minecraft().getWindow();
        return layout(context.fontWidth(title(context)) + 100,
                context.model() instanceof DimPanel panel ? panel.siu$settingsWidth() : -1,
                context.windowX(), context.windowY(), viewport.getGuiScaledWidth(), viewport.getGuiScaledHeight());
    }

    DesktopNativeLayout layout(int minimumWidth, int drawer, int x, int y, int width, int height) {
        var face = tank ? new DesktopWindowBounds(7, 17, 162, 68) : new DesktopWindowBounds(7, 17, 162, 108);
        int body = Math.max(minimumWidth, face.width());
        var layout = DesktopNativeLayout.builder().keep(tank ? "gauge" : "storage", face,
                (body - face.width()) / 2, 0).canvas(body, face.height());
        if (drawer < 0) return layout.build();

        // Reserve hit targets only for exposed pixels, including during the
        // publisher's eight-step animation. Fold to the other edge if needed.
        int right = body + DesktopInsets.SALT.horizontal();
        boolean left = x + right + 80 > width && x >= 83;
        int top = Math.max(-y, Math.min(4, height - y - 200));
        layout.exterior("toggle", new DesktopWindowBounds(176, 16, 20, 20), left ? -20 : right, top);
        if (drawer > 0) {
            int edge = left ? -drawer : right;
            layout.exterior("settings", new DesktopWindowBounds(176, 36, drawer, 180), edge, top + 20);
            // The texture has no left bevel here. The original player grid hid this edge.
            // Reuse the base panel's own unbroken rail and bottom corner behind the frame.
            layout.region(new DesktopNativeRegion("settings-edge", new DesktopWindowBounds(0, 0, 3, 177),
                    edge - 3, top + 20, false, List.of(), true));
            layout.region(new DesktopNativeRegion("settings-corner", new DesktopWindowBounds(0, 219, 3, 3),
                    edge - 3, top + 197, false, List.of(), true));
        }
        return layout.build();
    }
}
