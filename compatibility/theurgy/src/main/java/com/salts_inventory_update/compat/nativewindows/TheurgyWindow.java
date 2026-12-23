package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Retain the publisher's complete filter panel below its heading. The
 * original toolbar, mode indicators and attribute selector remain live. */
record TheurgyWindow(TheurgyMenus filter, boolean modern, boolean browserMessage)
        implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    TheurgyWindow(TheurgyMenus filter, boolean modern) {
        this(filter, modern, modern && TheurgyMenus.hasBrowserMessage());
    }

    static void install(String owner) {
        if (!DesktopEnvironment.isModLoaded(owner)) return;
        TheurgyMenus.bind(owner);
        for (var editor : TheurgyMenus.values())
            NativeWindowPolish.installTemplate(owner, editor.id(owner),
                    () -> new TheurgyWindow(editor, TheurgyMenus.MODERN.equals(owner)));
    }

    @Override public boolean supportsGhostIngredients() { return modern && browserMessage; }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(layout(), context.fontWidth(context.originalTitle()) + 100);
    }

    DesktopNativeLayout layout() {
        boolean list = filter == TheurgyMenus.LIST;
        // The legacy atlas reserves eight transparent pixels to the right
        // of each face. Excluding them centers the visible panel and toolbar.
        int width = (list ? 214 : 241) - (modern ? 0 : 8);
        int bottom = modern ? (list ? 99 : 87) : (list ? 99 : 85);
        var face = new DesktopWindowBounds(0, 14, width, bottom - 14);
        return DesktopNativeLayout.builder().keep("editor", face, 0, 0).build();
    }
}
