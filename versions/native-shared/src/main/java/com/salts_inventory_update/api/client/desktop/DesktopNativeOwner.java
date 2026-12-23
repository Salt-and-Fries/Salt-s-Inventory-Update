package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.client.DesktopContainerClient;
import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;

final class DesktopNativeOwner {
    private DesktopNativeOwner() {}

    static boolean active(Object menu, int session, @Nullable Object live, @Nullable DesktopWindowContext<?, ?> context) {
        return context != null && session > 0 && live == menu && context.model() == menu && context.sessionId() == session
                && context.visible() && context.inventoryAvailable() && context.windowHandle().isOpen();
    }

    static @Nullable AbstractContainerScreen<?> screenFor(GuiEventListener widget) {
        var frame = AutomaticNativeScope.current();
        if (frame == null || !(frame.screen() instanceof DesktopNativeWidgetInput host)) return null;
        var client = Minecraft.getInstance();
        if (client == null || !client.isSameThread() || !DesktopContainerClient.isDesktopVisible(client)) return null;
        var menu = frame.screen().getMenu();
        DesktopWindowContext<?, ?> context = frame.rendering() != null ? frame.rendering() : frame.input();
        if (!active(menu, menu.containerId, DesktopContainerClient.hostedMenu(menu.containerId), context)) return null;
        return listed(host, widget) ? frame.screen() : null;
    }

    static boolean listed(DesktopNativeWidgetInput host, GuiEventListener widget) {
        var widgets = host.desktopWidgets();
        for (int index = 0; index < widgets.size(); index++)
            if (widgets.get(index) == widget) return true;
        return false;
    }
}
