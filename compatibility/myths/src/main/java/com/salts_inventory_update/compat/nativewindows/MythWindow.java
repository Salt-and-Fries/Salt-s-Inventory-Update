package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep native art, buttons and tooltips in a single shared coordinate system. */
record MythWindow(String id) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install(boolean legacy) {
        if (!DesktopEnvironment.isModLoaded(MythMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> MythMenus.bind(legacy));
        for (String id : MythMenus.STATIONS)
            NativeWindowPolish.installTemplate(MythMenus.MOD, MythMenus.MOD + ":" + id, () -> new MythWindow(id));
    }

    @Override public boolean nativeSlotBackground(DesktopNativeContext<AbstractContainerMenu, Void> context, int slot) {
        // The podium paint starts a pixel above its actual slot at (80,20).
        // Draw a single standard cell aligned to the native hit target.
        return !id.equals("podium") || slot != 0;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var region = switch (id) {
            // The three manuscript rows straddle the usual y=17 crop. Keep
            // their full frame and book projection down to the inventory label.
            case "iaf_lectern" -> new DesktopWindowBounds(6, 12, 164, 60);
            case "dragon_forge" -> new DesktopWindowBounds(6, 20, 164, 44);
            case "podium" -> new DesktopWindowBounds(79, 19, 18, 18);
            default -> throw new IllegalArgumentException(id);
        };
        return NativeBatchLayouts.center(DesktopNativeLayout.builder().keep("machine", region, 0, 0).build(),
                context.fontWidth(context.originalTitle()) + 100);
    }
}
