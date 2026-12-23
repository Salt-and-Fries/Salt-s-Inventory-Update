package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Both generations use 180-wide dark panels with a 14-pixel title and
 * an 86-pixel player drawer. Keep the artwork between them, including
 * the cables feeding the top gauge and bottom edge of the Blend button. */
record StellarWindow(String name, boolean modern) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install(boolean modern) {
        if (!DesktopEnvironment.isModLoaded(StellarMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> StellarMenus.bind(modern));
        StellarMenus.forEach(modern, name -> NativeWindowPolish.installTemplate(StellarMenus.MOD,
                StellarMenus.MOD + ":" + name, () -> new StellarWindow(name, modern)));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (!modern) return context.originalTitle();
        // Both workbenches reuse a single block title for every subpage.
        // Stellaris draws a localized page name over that generic title.
        return switch (name) {
            case "rocket_station", "space_station_planner" -> Component.translatable("stellaris.screen." + name);
            case "engine_upgrade" -> Component.translatable("stellaris.screen.engine_upgrader");
            case "laboratory_research" -> Component.translatable("stellaris.screen.research");
            case "laboratory_vaccine" -> Component.translatable("stellaris.screen.vaccine");
            default -> context.originalTitle();
        };
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        int height = context.nativeView().imageBounds().height();
        int minimum = context.fontWidth(title(context)) + 100;
        return layout(height, minimum);
    }

    DesktopNativeLayout layout(int height, int minimum) {
        var layers = DesktopNativeLayout.builder();
        if (name.equals("antenna_menu") && !modern) {
            // These are native buttons above the screen, followed by the
            // text box and color square. The old inventory label begins at 94.
            layers.keep("address", new DesktopWindowBounds(5, 17, 170, 62), 0, 0)
                    .keep("actions", new DesktopWindowBounds(50, -37, 85, 20), 45, 62);
        } else {
            layers.keep("machine", new DesktopWindowBounds(5, 14, 170, height - 100), 0, 0);
            int right = DesktopInsets.SALT.left() + Math.max(170, minimum) + DesktopInsets.SALT.right();
            if (name.equals("antenna_menu")) {
                layers.exterior("whitelist", new DesktopWindowBounds(181, 0, 98, 132), right, 0);
            } else if (modern) {
                int tabs = switch (name) {
                    case "rocket_station", "engine_upgrade", "space_station_planner" -> 3;
                    case "laboratory_research", "laboratory_vaccine" -> 2;
                    default -> 0;
                };
                if (name.equals("space_station_planner"))
                    layers.exterior("recipes", new DesktopWindowBounds(-72, 0, 72, 138), -72, 0);
                // Vaccine draws both controls ten pixels lower than Research.
                int railTop = name.equals("laboratory_vaccine") ? 50 : 40;
                if (tabs > 0) layers.exterior("tabs", new DesktopWindowBounds(180, railTop, 16, tabs * 16),
                        right, DesktopInsets.SALT.top() + railTop - 14);
            }
        }
        return NativeBatchLayouts.center(layers.build(), minimum);
    }
}
