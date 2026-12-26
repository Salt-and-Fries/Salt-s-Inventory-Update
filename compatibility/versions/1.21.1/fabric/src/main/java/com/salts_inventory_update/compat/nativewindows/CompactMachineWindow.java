package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The publisher's return arrow exists only when opened from the room preview. */
final class CompactMachineWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        if (!DesktopEnvironment.isModLoaded(CompactMachineRooms.MOD)) return;
        DesktopClientApi.onClientStarted(client -> CompactMachineRooms.bind());
        NativeWindowPolish.installTemplate(CompactMachineRooms.MOD, CompactMachineRooms.MENU, CompactMachineWindow::new);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        // The provider uses an untranslated ID. Match the actual screen label.
        return Component.literal("Room Upgrades");
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var view = context.nativeView();
        var slots = view.slotBounds(0, 1, 2, 3, 4, 5, 6, 7, 8).orElseThrow();
        var layout = DesktopNativeLayout.builder();
        int left = 0;
        for (var control : view.widgets()) {
            var b = control.bounds();
            if (control.visible() && b.x() < 0 && b.width() == 8 && b.height() == 12) {
                layout.keep("preview", b, 0, (slots.height() - b.height()) / 2);
                left = b.width() + 4;
                break;
            }
        }
        return layout.keep("upgrades", slots, left, 0).build();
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
