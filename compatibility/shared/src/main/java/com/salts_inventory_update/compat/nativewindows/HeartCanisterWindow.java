package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Crop the original sockets as a group. Each stripe marks an allowed heart
 * tier, including both sides of the blade and the fifth socket on the soul amulet. */
record HeartCanisterWindow(String path, DesktopWindowBounds sockets)
        implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install(boolean classic) {
        // Both the bow and basic amulet have a colored stripe through y=78 inclusive.
        register("heart_amulet", classic, 50, 6, 76, 75);
        register("soul_heart_amulet", classic, 50, 6, 76, 75);
        register("blade_of_vitality", classic, 72, 4, 32, 78);
        if (!classic) register("vigor_bow", false, 68, 6, 49, 75);
    }

    private static void register(String path, boolean classic, int x, int y, int width, int height) {
        NativeWindowPolish.installTemplate("bhc", "bhc:" + path + (classic ? "_container" : ""),
            () -> new HeartCanisterWindow(path, new DesktopWindowBounds(x, y, width, height)));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return Component.translatable("container.bhc." + path);
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context.model() instanceof ClassicHeartSource source) source.siu$hostHeartContainer();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        int width = Math.max(sockets.width(), context.fontWidth(title(context)) + 36);
        return DesktopNativeLayout.builder().canvas(width, sockets.height())
            .keep("canisters", sockets, (width - sockets.width()) / 2, 0).build();
    }
}
