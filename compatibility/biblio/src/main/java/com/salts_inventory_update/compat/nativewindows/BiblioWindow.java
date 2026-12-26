package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the publisher's irregular shelving, equipment silhouettes, printing
 * controls and book binding. Each fragment ends before the inventory label. */
record BiblioWindow(String id) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install(boolean modern) {
        if (!DesktopEnvironment.isModLoaded(BiblioMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> BiblioMenus.bind(modern));
        for (String id : BiblioMenus.MENUS)
            NativeWindowPolish.installTemplate(BiblioMenus.MOD, BiblioMenus.MOD + ":" + id,
                    () -> new BiblioWindow(id));
    }

    @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int index) {
        // Four equipped pieces compare directly against the stand's four
        // wells. The 36 ordinary inventory slots in between stay detached.
        return id.equals("fancy_armor_stand") && index >= 40 && index < 44;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var body = switch (id) {
            case "bookcase" -> new DesktopWindowBounds(16, 16, 144, 43);
            case "cookie_jar" -> new DesktopWindowBounds(31, 21, 114, 47);
            case "disc_rack" -> new DesktopWindowBounds(7, 33, 162, 18);
            case "shelf", "tool_rack", "potion_shelf" -> new DesktopWindowBounds(52, 14, 72, 56);
            case "label" -> new DesktopWindowBounds(34, 25, 108, 37);
            case "fancy_armor_stand" -> new DesktopWindowBounds(79, 7, 64, 72);
            case "fancy_crafter" -> new DesktopWindowBounds(16, 16, 144, 79);
            case "printing_table" -> new DesktopWindowBounds(16, 6, 147, 64);
            case "slotted_book" -> new DesktopWindowBounds(15, 0, 146, 126);
            default -> throw new IllegalArgumentException(id);
        };
        var plan = DesktopNativeLayout.builder().keep(id.equals("slotted_book") ? "editor" : "machine", body, 0, 0);
        return NativeBatchLayouts.center(plan.build(), context.fontWidth(context.originalTitle()) + 100);
    }
}
