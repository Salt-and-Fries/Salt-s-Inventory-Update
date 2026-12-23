package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class FarmWindows {
    public interface Ghosts {
        void siu$clearGhosts();
    }

    private FarmWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(FarmMenus.MOD, FarmMenus::install));
        NativeWindowPolish.installTemplate(FarmMenus.MOD, FarmMenus.MARKET, MarketView::new);
        NativeWindowPolish.install(FarmMenus.MOD, FarmMenus.BIN, view -> bin());
        NativeWindowPolish.install(FarmMenus.MOD, FarmMenus.BARREL, view -> barrel());
    }

    static DesktopNativeLayout bin() {
        // Both 3x2 wells, the native sale arrow and the fill meter under the input.
        return DesktopNativeLayout.builder().keep("shipping", new DesktopWindowBounds(19, 19, 146, 48), 0, 0).build();
    }

    static DesktopNativeLayout barrel() {
        return DesktopNativeLayout.builder().keep("fishing", new DesktopWindowBounds(36, 25, 97, 36), 0, 0).build();
    }

    static DesktopNativeLayout market(DesktopNativeView view) {
        // The Cooking and Farming catalogs share a raised search tab and category rail.
        // The stall repeats its static title in the inset. Use the adjacent strip
        // of original inset material there and keep the live price below the wells.
        return KitchenWindows.recipes(view).toBuilder()
                .hide(new DesktopWindowBounds(8, 8, 84, 13))
                .region(new DesktopNativeRegion("stall", new DesktopWindowBounds(8, 22, 84, 13), 1, 15, false, List.of()))
                .build();
    }

    abstract static class Market implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return market(context.nativeView());
        }
    }
}
