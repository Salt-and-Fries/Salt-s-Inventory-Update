package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class DankClient {
    private DankClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(mc -> CompatibilityRegistrations.register("dankstorage", () -> {
                DesktopClientApi.registerNativeMatcher(DankVersion.ID, 95, DankWindows.install(),
                        lookup -> true, lookup -> new DankVersion.View());
                // Slots follow the hovered session after a player-inventory
                // transfer, even though that click moved keyboard focus.
                DesktopClientApi.registerBuiltinAttachment(DankVersion.ID, DesktopWorkspaceWindow.Kind.OTHER,
                        menu -> menu instanceof DankContents, DankVersion.Lock::new);
        }));
    }

    abstract static class Template implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            var view = context.nativeView();
            if (context.model() instanceof DankContents menu)
                return DankLayout.bag(menu.siu$dankRows(), view, context.minecraft().getWindow().getGuiScaledWidth());
            // A mismatched tier has a standalone frequency repair form. The
            // explanation below the editor wraps differently with each locale.
            return DesktopNativeLayout.automatic(view.imageBounds());
        }

        static void receiveGhost(DesktopWindowContext<AbstractContainerMenu, Void> context, byte[] data) {
            var owner = context.model();
            if (!(owner instanceof DankContents)) return;
            var player = context.minecraft().player;
            if (player == null) return;
            var packet = DankWindows.decodeGhost(player, data);
            var previous = player.containerMenu;
            player.containerMenu = owner;
            try {
                packet.handleClient();
            } finally {
                player.containerMenu = previous;
            }
        }
    }
}
