package com.salts_inventory_update.api.server.desktop;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface DesktopServerSessionContext<T extends AbstractContainerMenu, S> {
    ServerPlayer player();

    T menu();

    int sessionId();

    String sourceKey();

    boolean visible();

    /**
     * True only during closed() for an authenticated request to close this individual window.
     * Workspace cleanup, linked windows, replacement and invalidation report false.
     * Client intent is advisory. Revalidate the player and source before offering a parent menu.
     */
    default boolean individualClose() { return false; }

    S state();

    void sendToClient(ResourceLocation channel, byte[] data);

    /** Acquires once per parent lifetime and actual inventory identity. Empty means unavailable or unauthorized. */
    java.util.Optional<DesktopCompanionLease> acquireCompanion(DesktopCompanionSpec spec);

    /** Returns a copy of the authenticated player's shared desktop cursor.
     * Available only on the server thread while this session is alive. */
    net.minecraft.world.item.ItemStack carriedStack();

    /** Commits a native menu action's cursor to the desktop and clears detached
     * menu copies. Call broadcastChanges() after completing the action. */
    void setCarriedStack(net.minecraft.world.item.ItemStack stack);

    void broadcastChanges();
}
