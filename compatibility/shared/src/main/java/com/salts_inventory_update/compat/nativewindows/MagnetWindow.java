package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import java.lang.reflect.Field;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** WidgetContainerScreen paints its own translated heading above the controls.
 * The menu provider sends an empty title, so put the same name in the desktop header. */
record MagnetWindow(MagnetControls panel, HeldStack held) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    // Server clicks renew ObjectBaseContainer.object through validateObjectOrClose.
    // On the client a slot snapshot replaces the stack, while the dummy filter
    // slots ignore set() and keep reading the menu's cached object.
    private record HeldStack(Field index, Field object) {
        static HeldStack bind() {
            try {
                var type = Class.forName("com.supermartijn642.simplemagnets.gui.MagnetContainer");
                var object = Class.forName("com.supermartijn642.core.gui.ObjectBaseContainer").getDeclaredField("object");
                object.setAccessible(true);
                return new HeldStack(type.getField("slot"), object);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot resolve the magnet item binding", error);
            }
        }
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (held == null) return;
        var player = context.minecraft().player;
        if (player == null) return;
        var menu = context.model();
        try {
            var current = player.getInventory().getItem(held.index().getInt(menu));
            if (current != held.object().get(menu) && !current.isEmpty()) held.object().set(menu, current);
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Cannot refresh magnet filters", error);
        }
    }

    static void install() {
        for (var panel : MagnetControls.values())
            NativeWindowPolish.installTemplate(MagnetControls.MOD, panel.id,
                    () -> new MagnetWindow(panel, panel == MagnetControls.HELD ? HeldStack.bind() : null));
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
