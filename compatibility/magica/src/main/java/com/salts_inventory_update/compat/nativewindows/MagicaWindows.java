package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep each piece of artwork intact up to the seam with the player inventory. */
final class MagicaWindows {
    private MagicaWindows() {}

    static void install(boolean legacy) {
        if (!DesktopEnvironment.isModLoaded(MagicaMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> MagicaMenus.register(legacy));
        NativeWindowPolish.install(MagicaMenus.MOD, MagicaMenus.RIFT.id, NativeWindowPolish::slots);
        NativeWindowPolish.installTemplate(MagicaMenus.MOD, MagicaMenus.RUNES.id, () -> new Held(176, 50));
        NativeWindowPolish.installTemplate(MagicaMenus.MOD, MagicaMenus.BOOK.id, () -> new Held(256, 160));
        NativeWindowPolish.install(MagicaMenus.MOD, MagicaMenus.TABLE.id, view -> panel(220, 165));
        if (legacy) NativeWindowPolish.install(MagicaMenus.MOD, MagicaMenus.OBELISK.id,
            view -> DesktopNativeLayout.builder().canvas(90, 34)
                .keep("fuel", new DesktopWindowBounds(78, 30, 18, 34), 36, 0).build());
    }

    private static DesktopNativeLayout panel(int width, int height) {
        return DesktopNativeLayout.builder().keep("panel", new DesktopWindowBounds(0, 0, width, height), 0, 0).build();
    }

    private record Held(int width, int height) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return panel(width, height);
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            var title = context.originalTitle();
            var player = context.minecraft().player;
            if (player == null || !title.getString().isEmpty()) return title;
            int source = DesktopMenuBindings.itemSourceSlot(context.model());
            return source < 0 ? title : player.getInventory().getItem(source).getHoverName();
        }
    }
}
