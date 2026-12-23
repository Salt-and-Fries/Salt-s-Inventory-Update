package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.client.DesktopContainerClient;
import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/**
 * Outcome of routing an action emitted by an original container screen.
 * Only UNHOSTED may fall through to that screen's ordinary transport.
 */
public enum DesktopNativePayload {
    UNHOSTED, REFUSED, QUEUED;

    static DesktopNativePayload route(AbstractContainerScreen<?> owner, Predicate<DesktopInputContext<?, ?>> send) {
        var client = Minecraft.getInstance();
        if (client == null || !client.isSameThread()) return REFUSED;
        var frame = AutomaticNativeScope.current();
        var menu = owner.getMenu();
        var live = DesktopContainerClient.hostedMenu(menu.containerId);
        boolean desktop = DesktopContainerClient.isDesktopVisible(client);
        if (frame == null) return !desktop && live != menu ? UNHOSTED : REFUSED;
        if (!desktop || frame.screen() != owner || frame.rendering() != null) return REFUSED;
        return dispatch(menu, menu.containerId, live, frame.input(), send);
    }

    static DesktopNativePayload dispatch(Object menu, int sessionId, Object live, DesktopInputContext<?, ?> input,
                                          Predicate<DesktopInputContext<?, ?>> send) {
        if (input == null || sessionId <= 0 || live != menu || input.model() != menu || input.sessionId() != sessionId
                || !input.visible() || !input.inventoryAvailable() || !input.windowHandle().isOpen()) return REFUSED;
        return send.test(input) ? QUEUED : REFUSED;
    }
}
