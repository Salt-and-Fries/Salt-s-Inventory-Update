package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the owner's name, type-specific instructions, energy indicator and real
 * range/work buttons. The original title and player rows belong to the desktop. */
final class PylonWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        for (var id : PylonSlots.MENUS)
            NativeWindowPolish.installTemplate(PylonSlots.MOD, id, PylonWindow::new);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var layout = DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(6, 5, 164, 68), 0, 0)
                .hide(new DesktopWindowBounds(6, 5, 109, 15)).build();
        return NativeBatchLayouts.center(layout, context.fontWidth(context.originalTitle()) + 72);
    }
}
