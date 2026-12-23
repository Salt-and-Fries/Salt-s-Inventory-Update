package com.salts_inventory_update.api.server.desktop;

import net.minecraft.world.inventory.AbstractContainerMenu;

@FunctionalInterface
public interface DesktopServerPayloadHandler<T extends AbstractContainerMenu> {
    void handle(DesktopServerPayloadContext<T> context);

    /**
     * An authenticated native control whose messages can wait for preceding
     * acknowledgements. Use when one input emits several dependent actions,
     * such as attaching trackers and selecting a tool panel. Messages retain
     * their order and are discarded if the owning session ends. Ordinary
     * optimistic controls still require immediate dispatch.
     */
    @FunctionalInterface
    interface Ordered<T extends AbstractContainerMenu> extends DesktopServerPayloadHandler<T> {}

    /**
     * An absolute value from a native editor, such as the complete contents of a text field.
     * Queued clients may replace adjacent unsent values on the same session and channel.
     * Never use for increments, transactions, or channels addressing multiple fields.
     */
    @FunctionalInterface
    interface LatestValue<T extends AbstractContainerMenu> extends Ordered<T> {}
}
