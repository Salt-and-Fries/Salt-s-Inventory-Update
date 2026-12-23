package com.salts_inventory_update.compat.railcraft;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeBatchLayouts;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import mods.railcraft.world.inventory.RailcraftMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class RailWindows extends CompactNativeTemplate<Void> {
    // Client-thread index of expected types only. The desktop owns all
    // actual menu references and authenticates each update at delivery.
    private static final Int2ObjectOpenHashMap<MenuType<?>> LIVE = new Int2ObjectOpenHashMap<>();

    private RailWindows(String name) {
        super(view -> layout(name, view));
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> RailMenus.bind());
        for (String name : RailMenus.MENUS)
            NativeWindowPolish.installTemplate(RailMenus.MOD, RailMenus.MOD + ":" + name, () -> new RailWindows(name));
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        LIVE.put(context.sessionId(), context.model().getType());
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        LIVE.remove(context.sessionId(), context.model().getType());
    }

    public static AbstractContainerMenu widgetOwner(AbstractContainerMenu ordinary, int windowId) {
        if (ordinary.containerId == windowId) return ordinary;
        var type = LIVE.get(windowId);
        if (type == null) return ordinary;
        var menu = DesktopClientApi.findHostedMenu(windowId, type);
        return menu instanceof RailcraftMenu ? menu : ordinary;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(super.nativeLayout(context), context.fontWidth(title(context)) + 72);
    }

    private static DesktopNativeLayout layout(String name, DesktopNativeView view) {
        // The default image uses a 14px title and a 94px player tray.
        var image = view.imageBounds();
        var panel = new DesktopWindowBounds(0, 14, image.width(), image.height() - 108);
        return DesktopNativeLayout.builder().keep("machine", panel, 0, 0).build();
    }
}
