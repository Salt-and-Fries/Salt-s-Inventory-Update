package com.salts_inventory_update.api.server.desktop;

import net.minecraft.world.inventory.AbstractContainerMenu;

/** Explicit opt-in for a custom menu that can authorize server-resolved recipe transfers. */
@FunctionalInterface
public interface DesktopTransferHandler<T extends AbstractContainerMenu, S> extends DesktopServerWindowHandler<T, S> {
    /** Return an explicit decision for this live session. Unsupported recipes must remain disabled. */
    DesktopTransferDecision validateTransfer(DesktopTransferRequest<T, S> request);
}
