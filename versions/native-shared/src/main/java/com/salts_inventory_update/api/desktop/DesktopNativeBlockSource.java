package com.salts_inventory_update.api.desktop;

import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

/**
 * An automatic native menu whose slots wrap a placed block entity can declare
 * its position when the menu provider and the slot containers hide the owner.
 * The server captures the exact block entity once, in the player's current
 * level. Unloading, removal or replacement invalidates the session even when
 * the original menu checks distance alone. A missing block cannot grant access.
 *
 * <p>Return null to keep ordinary inference. Physical item ownership takes
 * precedence. Leave portable and virtual block entities to their native rules.
 */
@FunctionalInterface
public interface DesktopNativeBlockSource {
    @Nullable BlockPos desktopSourcePosition();
}
