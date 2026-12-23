package com.salts_inventory_update.compat.fieldnet;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowPresentation;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class BblWindows {
    private BblWindows() {}

    public static void initializeClient() {
        initializeClient(Panel::new);
    }

    static void initializeClient(java.util.function.Function<String, Panel> panels) {
        for (String page : BblMenus.PAGES) {
            if (!page.equals("router_manager")) {
                NativeWindowPolish.installTemplate("routers", BblMenus.id(page), () -> panels.apply(page));
            }
        }
    }

    private static boolean tabs(DesktopNativeView view) {
        return view.screenType().equals("com.benbenlaw.routers.screen.RouterExportScreen")
                || view.screenType().equals("com.benbenlaw.routers.screen.RouterImportScreen");
    }

    private static DesktopNativeLayout layout(DesktopNativeView view, String page) {
        var plan = DesktopNativeLayout.builder();
        int height = view.imageBounds().height();
        if (page.equals("config")) {
            return plan.keep("editor", new DesktopWindowBounds(4, 16, 168, 54), 0, 0).build();
        }
        // The original importer and exporter share their menu types with
        // combined routers. Only the combined screens draw external tabs.
        if (tabs(view)) plan.exterior("tabs", new DesktopWindowBounds(0, -28, 54, 28), 0, -28);
        if (height == 172 || height == 155) {
            plan.keep("machine", new DesktopWindowBounds(4, 16, 168, height - 113), 0, 0);
        } else {
            // Keep the right-hand back, rename and hybrid buttons beside the
            // working area. The inventory legend starts at y=72.
            plan.keep("machine", new DesktopWindowBounds(4, 4, 168, 68), 0, 0)
                    .hide(new DesktopWindowBounds(4, 4, page.equals("item_filter") ? 146 : 130, 12));
        }
        return plan.build();
    }

    static class Panel extends CompactNativeTemplate<Void> implements DesktopWindowPresentation {
        private final boolean filters;

        Panel(String page) {
            super(view -> layout(view, page));
            filters = !page.equals("config") && !page.equals("distributor");
        }

        @Override public boolean supportsGhostIngredients() { return filters; }
        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            return BblControls.title(context.model(), context.originalTitle(), context.minecraft().level);
        }

        @Override public List<DesktopWindowRegion> externalRegions(DesktopWindowContext<?, ?> context) {
            return tabs(((DesktopNativeContext<?, ?>) context).nativeView())
                    ? List.of(DesktopWindowRegion.visualAndInteractive(0, -28, 54, 28)) : List.of();
        }
    }
}
