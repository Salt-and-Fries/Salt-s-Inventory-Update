package com.salts_inventory_update.api.client.desktop;

import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/**
 * Opts a client-only dialog into its parent's menu and payload lifetime on
 * Minecraft 1.20.1, 1.21.1 and 26.1.2. Other targets ignore this marker. The dialog
 * must have no menu, or an untyped local menu with ID zero. A server-opened
 * menu always needs its own session. Return to the exact parent on completion.
 */
public interface DesktopNativeDialog {
    /** Return the actual originating screen instance, or null for standalone use. */
    @Nullable Screen desktopNativeParent();
}
