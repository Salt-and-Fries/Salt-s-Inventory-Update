package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import me.almana.logisticsnetworks.menu.FilterMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class LogisticsWindows {
    private LogisticsWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> LogisticsMenus.install());
        for (String name : LogisticsMenus.EDITORS)
            NativeWindowPolish.installTemplate(LogisticsMenus.MOD, LogisticsMenus.MOD + ":" + name + "_menu",
                    () -> new Editor(name));
    }

    static DesktopNativeLayout layout(String name, int filterPlayerY, DesktopWindowBounds detail) {
        if (detail != null) return DesktopNativeLayout.builder().keep("details", detail, 0, 0).build();
        // The two large panels have toolbar buttons on their title line. The
        // filter's header also contains the bound editor's only return control.
        var bounds = switch (name) {
            case "node", "clipboard" -> new DesktopWindowBounds(4, 2, 248, 197);
            case "pattern_setter" -> new DesktopWindowBounds(4, 19, 168, 51);
            case "recipe_card" -> new DesktopWindowBounds(4, 16, 180, 142);
            case "filter" -> new DesktopWindowBounds(4, 3, 168, filterPlayerY - 15);
            default -> throw new IllegalArgumentException("Unknown logistics editor " + name);
        };
        return DesktopNativeLayout.builder().keep("editor", bounds, 0, 0).build();
    }

    private record Editor(String name) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public boolean supportsGhostIngredients() { return !name.equals("pattern_setter"); }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            int inventory = context.model() instanceof FilterMenu filter ? filter.getPlayerInventoryY() : 0;
            return layout(name, inventory, context.nativeView().widgetBounds(LogisticsPage.ID).orElse(null));
        }
    }
}
