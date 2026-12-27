package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class EnderWindows extends CompactNativeTemplate<Void> {
    private final EnderMenus endpoint;
    private Component caption;

    static void install() {
        for (var endpoint : EnderMenus.values()) {
            if (!DesktopEnvironment.isModLoaded(endpoint.mod)) continue;
            DesktopClientApi.onClientStarted(client -> endpoint.bind());
            NativeWindowPolish.installTemplate(endpoint.mod, endpoint.id, () -> new EnderWindows(endpoint));
        }
    }

    private EnderWindows(EnderMenus endpoint) {
        super(NativeWindowPolish::slots);
        this.endpoint = endpoint;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(super.nativeLayout(context), context.fontWidth(title(context)) + 30);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (endpoint == EnderMenus.KEY) return context.originalTitle();
        if (caption == null) {
            // The native owner shares the old title row at x=170. Include
            // it in the new title budget, even on a narrow 3-column network.
            var owner = owner(context.model());
            var name = context.originalTitle();
            caption = owner == null ? name : name.copy().append(" (").append(owner).append(")");
        }
        return caption;
    }

    private static Component owner(AbstractContainerMenu menu) {
        try {
            // Each menu points to a single channel. Forge snapshots its mutable
            // frequency at cache creation. Newer releases use a record.
            var storage = menu.getClass().getField("chestInv").get(menu);
            var frequency = storage.getClass().getField("freq").get(storage);
            var type = frequency.getClass();
            if (!type.isRecord()) return (Component) type.getMethod("getOwnerName").invoke(frequency);
            return (Component) ((Optional<?>) type.getMethod("ownerName").invoke(frequency)).orElse(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Ender Storage's frequency owner", failure);
        }
    }
}
