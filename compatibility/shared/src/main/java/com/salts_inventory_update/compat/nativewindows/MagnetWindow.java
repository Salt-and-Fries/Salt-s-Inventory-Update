package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** WidgetContainerScreen paints its own translated heading above the controls.
 * The menu provider sends an empty title, so put the same name in the desktop header. */
record MagnetWindow(MagnetControls panel) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        for (var panel : MagnetControls.values())
            NativeWindowPolish.installTemplate(MagnetControls.MOD, panel.id, () -> new MagnetWindow(panel));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return Component.translatable("simplemagnets." + switch (panel) {
            case HELD -> "gui.magnet.title";
            case BASIC -> "block.basic_demagnetization_coil";
            case FILTERED -> "block.advanced_demagnetization_coil";
        });
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        int top = panel == MagnetControls.HELD ? 21 : 23;
        int bottom = switch (panel) {
            case HELD -> 100;
            case BASIC -> 77;
            case FILTERED -> 109;
        };
        var body = new DesktopWindowBounds(4, top, context.nativeView().imageBounds().width() - 8, bottom - top);
        var layout = DesktopNativeLayout.builder().keep("machine", body, 0, 0).build();
        return NativeBatchLayouts.center(layout, context.fontWidth(title(context)) + 72);
    }

    @Override public boolean nativeSlotBackground(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
        return true;
    }
}
