package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.integration.DesktopClientEvents;
import net.minecraft.world.item.ItemStack;

/**
 * An item tooltip may own a binding that would normally grab the camera or move the player.
 * Called on the client thread on press and while held, only over a nonempty
 * item. The code identifies the physical key (including the side of Alt) or
 * mouse button. A true result reserves the binding for this sample only.
 * Do not change the stack, send input, or assume a matching release callback.
 */
@FunctionalInterface
public interface DesktopMouseFocus {
    boolean reserved(int code, boolean mouseButton, ItemStack hovered);

    static DesktopSubscription register(DesktopMouseFocus owner) {
        return DesktopClientEvents.registerMouseFocus(owner);
    }
}
