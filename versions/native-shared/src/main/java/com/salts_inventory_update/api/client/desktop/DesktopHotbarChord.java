package com.salts_inventory_update.api.client.desktop;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.integration.DesktopClientEvents;
import net.minecraft.client.KeyMapping;
import org.jspecify.annotations.Nullable;

/**
 * A world shortcut that shares a held modifier with the standalone hotbar.
 * Calls run on the client thread. Observe live bindings and display state only.
 * Core can dismiss the passive hotbar while leaving the original keyboard
 * event for Minecraft. It never transfers a carried stack or a window.
 */
public interface DesktopHotbarChord {
    /** Return the modifier mapping for this bound keyboard trigger, or null if unrelated. */
    @Nullable KeyMapping modifierFor(InputConstants.Key trigger);

    /** True only while the shortcut's world overlay or held-item gesture is accepting input. */
    boolean active();

    static DesktopSubscription register(DesktopHotbarChord owner) {
        return DesktopClientEvents.registerHotbarChord(owner);
    }
}
