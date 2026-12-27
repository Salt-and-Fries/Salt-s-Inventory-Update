package com.salts_inventory_update.compat.neovitae;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class VitaeWindows {
    private VitaeWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> VitaeMenus.bind());
        for (String menu : VitaeMenus.MACHINES) {
            NativeWindowPolish.installTemplate(VitaeMenus.MOD, VitaeMenus.MOD + ":" + menu, () -> new Panel(menu));
        }
    }

    private record Panel(String menu) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof NativeCraftingOwner target && context instanceof DesktopNativeContext<?, ?> owner)
                target.siu$recipeOwner(owner);
        }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof NativeCraftingOwner target) target.siu$recipeOwner(null);
        }

        @Override public boolean supportsGhostIngredients() {
            return menu.equals("routing_node") || menu.equals("sanguine_crafter");
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            if (menu.equals("routing_node")) {
                for (var widget : context.nativeView().widgets()) {
                    if (widget.id().equals("vitae/components")) {
                        return DesktopNativeLayout.builder().keep("components", widget.bounds(), 0, 0).build();
                    }
                }
            }
            return layout(menu);
        }
    }

    // Native pixels in the 1.1.60 artwork. Keep the full bands containing
    // controls, gauges and labels for side priority, rates and structure state.
    static DesktopNativeLayout layout(String menu) {
        var body = switch (menu) {
            // The athanor input grid starts at item y=14, with its well at y=13.
            case "arc_menu" -> new DesktopWindowBounds(6, 13, 164, 97);
            case "hellfire_forge" -> new DesktopWindowBounds(6, 14, 156, 92);
            case "tabula_vitae" -> new DesktopWindowBounds(6, 14, 164, 92);
            case "teleposer" -> new DesktopWindowBounds(79, 14, 18, 18);
            case "sanguine_crafter" -> new DesktopWindowBounds(7, 16, 190, 132);
            case "routing_node" -> new DesktopWindowBounds(7, 17, 164, 113);
            case "master_routing_node" -> new DesktopWindowBounds(7, 14, 162, 47);
            case "spirit_cache" -> new DesktopWindowBounds(7, 17, 162, 54);
            // The current sigil has an extra three-pixel outline on every side.
            case "sigil_holding" -> new DesktopWindowBounds(4, 13, 168, 24);
            default -> throw new IllegalArgumentException(menu);
        };
        int width = menu.equals("teleposer") ? 104 : body.width();
        return DesktopNativeLayout.builder().canvas(width, body.height())
                .keep("face", body, (width - body.width()) / 2, 0).build();
    }
}
