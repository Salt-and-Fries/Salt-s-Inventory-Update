package com.salts_inventory_update.api.server.desktop;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface DesktopServerPayloadContext<T extends AbstractContainerMenu> extends DesktopServerSessionContext<T, Object> {
    ResourceLocation channel();

    byte[] data();

    /**
     * Pick up one complete crafting result through the session's ordinary slot-click
     * path. Uses the authoritative desktop cursor, enforces source locks and refuses
     * incompatible or partial stacks. Returns true only when the cursor grew.
     * Call broadcastChanges() after the action or bounded series of actions.
     */
    boolean pickupCraftingResult(int slotIndex);

    /**
     * Runs one synchronous native receiver against a copy of the shared cursor
     * in this menu. Protects the temporary result from intermediate menu
     * broadcasts, commits it on normal return and requests a final sync.
     * The receiver must keep this session open and must not nest cursor
     * actions or write the shared cursor directly. A failure preserves the
     * original cursor but cannot roll back unrelated publisher mutations.
     */
    void withNativeCursor(Runnable receiver);

    /** Reports a mod-specific action refusal without granting any mutation privilege. */
    default void reject(String reason) {
        java.util.Objects.requireNonNull(reason, "reason");
        if (reason.length() > 512) throw new IllegalArgumentException("Action rejection reason is too long");
        com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
            com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.WARNING,
            this.sourceKey(), "custom-action:" + this.channel(), reason, null);
    }
}
