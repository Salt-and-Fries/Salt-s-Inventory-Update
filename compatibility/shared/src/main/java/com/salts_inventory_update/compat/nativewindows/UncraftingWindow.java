package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class UncraftingWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private UncraftingWindow() {}

    static void install() {
        NativeWindowPolish.installTemplate(UncraftingControls.MOD, UncraftingControls.MENU, UncraftingWindow::new);
    }

    @Override
    public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // Forge 4.3 has no recipe button above the output well.
        if (DesktopEnvironment.isModLoaded("forge")) {
            return DesktopNativeLayout.builder()
                    .keep("assembly", new DesktopWindowBounds(7, 16, 162, 54), 0, 0)
                    .build();
        }
        // Retain the raised book and the ghost parts over the assembly grid.
        return DesktopNativeLayout.builder()
                .keep("assembly", new DesktopWindowBounds(7, 16, 135, 54), 0, 9)
                .keep("output", new DesktopWindowBounds(142, 7, 27, 63), 135, 0)
                .build();
    }

    @Override
    public boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu, Void> input,
                                 double x, double y, double horizontal, double vertical) {
        // Forge has a single wheel axis and updates its local preview directly.
        // Later publishers read the horizontal axis even on a vertical wheel.
        if (DesktopEnvironment.isModLoaded("forge") || !(input instanceof DesktopNativeContext<?, ?> context))
            return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        int cursor = wheelCursor(point.x(), point.y());
        if (cursor < 0) return false;
        double delta = vertical != 0 ? vertical : horizontal;
        if (delta == 0) return true;
        int operation = 2 * cursor + (delta > 0 ? 0 : 1);
        var type = java.util.Objects.requireNonNull(BuiltInRegistries.MENU.getKey(input.model().getType()));
        input.sendPayload(type.withPath("switch_uncrafting_operation"), new byte[]{0, 0, 0, (byte) operation});
        return true;
    }

    static int wheelCursor(double x, double y) {
        if (x > 27 && x < 33 && y > 56 && y < 69) return 1;
        if (y <= 22 || y >= 64) return -1;
        if (x > 40 && x < 54) return 0;
        return x > 121 && x < 135 ? 2 : -1;
    }
}
