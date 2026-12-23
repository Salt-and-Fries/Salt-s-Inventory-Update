package com.salts_inventory_update.api.client.desktop;

import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/**
 * Opts a client-only dialog into its parent's menu and payload lifetime on
 * Minecraft 1.20.1, 1.21.1, 1.21.11, 26.1.2 and 26.2. Other targets ignore this marker. The dialog
 * must have no menu, or an untyped local menu with ID zero. A server-opened
 * menu always needs its own session. Return to the exact parent on completion.
 */
public interface DesktopNativeDialog {
    /**
     * Return the actual originating screen instance, or null for standalone use.
     * The input owner is supplied only for the current hosted input or reply.
     * A dialog that stores a menu instead of a parent must match its identity
     * before returning this screen. Returning a different owner cannot adopt its session.
     */
    @Nullable Screen desktopNativeParent(@Nullable Screen inputOwner);

    /**
     * Opt a native template into receiving a specific server reply as input to
     * its live screen on 1.21.1 and 26.1.2. This supports client-only dialogs
     * that require server confirmation before opening. A hidden or replaced
     * owner cannot open a dialog. Ordinary menu state updates stay unscoped.
     */
    interface Replies {
        boolean opensNativeDialog(String channel);
    }
}
