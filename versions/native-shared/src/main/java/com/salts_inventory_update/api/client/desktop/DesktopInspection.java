package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.client.DesktopContainerClient;
import com.salts_inventory_update.internal.desktop.ItemInspections;
import com.salts_inventory_update.network.DesktopPackets;
import java.nio.ByteBuffer;
import java.util.function.BooleanSupplier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * One desktop hover sample. An empty target and slot -1 identify the player's own model.
 * The stack is a snapshot. The owner's top edge is in GUI coordinates so hover artwork can
 * avoid the title bar. Catalog entries have their owner's serial and an ephemeral request
 * callback. Resolve a fresh sample before sending and never retain callbacks between ticks.
 */
public record DesktopInspection(int sessionId, int slotId, ItemStack target, int ownerTop,
        long entrySerial, @Nullable BooleanSupplier catalogRequest) {
    public DesktopInspection(int sessionId, int slotId, ItemStack target, int ownerTop) {
        this(sessionId, slotId, target, ownerTop, -1, null);
    }

    /** Opt in on a window definition only for a virtual catalog with its own server inspection action. */
    public interface Catalog<T, S> {
        /**
         * Return a snapshot for a visible, stored item or null for regular slot handling.
         * The request must validate the same live entry and use its owner's authenticated action.
         */
        @Nullable DesktopInspection inspectCatalog(DesktopInputContext<T, S> context, double x, double y);
    }

    /**
     * Request inspection by the tool on the server cursor. Ordinary slots send only the
     * slot ID. A catalog delegates to the owner. True means the request was queued.
     */
    public boolean request() {
        if (catalogRequest != null) return catalogRequest.getAsBoolean();
        return DesktopContainerClient.sendCustomPayload(sessionId, DesktopPackets.id(ItemInspections.CHANNEL),
            ByteBuffer.allocate(Integer.BYTES).putInt(slotId).array());
    }
}
