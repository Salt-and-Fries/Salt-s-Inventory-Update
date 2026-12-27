package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.compat.enderio.mixin.PickerAccess;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

final class PickerActions {
    private PickerActions() {}

    static boolean handle(AbstractContainerScreen<?> screen, DesktopNativeContext<?, ?> context,
                          DesktopNativeLayout.Point source, int button) {
        if (button != 0 || !(source.regionId().equals("back") || source.regionId().equals("confirm"))) return false;
        context.windowHandle().close();
        return true;
    }

    static void advance(PickerAccess access, boolean forward) {
        access.siu$cycle(forward);
    }

    static void choose(PickerAccess access, Enum<?> option) {
        access.siu$setter().accept(option);
    }

    static boolean scroll(AbstractWidget widget, double x, double y, double horizontal, double vertical) {
        if (vertical == 0) return false;
        advance((PickerAccess) widget, vertical < 0);
        return true;
    }

    static void paint(DesktopRenderContext<?, ?> context, AbstractWidget icon, int x, int y) {
        // The native widget appends tooltips to a separate SelectionScreen.
        // Do not fill its unrendered list while displaying the detached chooser.
        icon.render(context.nativeGraphics(), -1, -1, 0f);
        if (icon.isMouseOver(x, y))
            context.tooltip(icon.getMessage(), context.mouseX(), context.mouseY());
    }
}
