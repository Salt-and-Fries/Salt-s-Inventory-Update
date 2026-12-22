package com.salts_inventory_update.api.server.desktop;

import net.minecraft.world.inventory.AbstractContainerMenu;

@FunctionalInterface
public interface DesktopServerPayloadHandler<T extends AbstractContainerMenu> {
    void handle(DesktopServerPayloadContext<T> context);

    /**
     * An absolute value from a native editor, such as the complete contents of a text field.
     * Queued clients may replace adjacent unsent values on the same session and channel.
     * Never use for increments, transactions, or channels addressing multiple fields.
     */
    @FunctionalInterface
    interface LatestValue<T extends AbstractContainerMenu> extends DesktopServerPayloadHandler<T> {}
}
