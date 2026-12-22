package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.client.DesktopContainerClient;
import com.salts_inventory_update.internal.desktop.ItemInspections;
import com.salts_inventory_update.network.DesktopPackets;
import java.nio.ByteBuffer;
import net.minecraft.world.item.ItemStack;

/**
 * One desktop hover sample. An empty target and slot -1 identify the player's own model.
 * The stack is a snapshot. The owner's top edge is in GUI coordinates so hover artwork can
 * avoid the title bar. Resolve a fresh sample before sending an inspection request.
 */
public record DesktopInspection(int sessionId, int slotId, ItemStack target, int ownerTop) {
    /**
     * Request inspection by the tool on the server cursor. Only the slot ID travels on the
     * authenticated session. True means queued, not that the upstream tool accepts this target.
     */
    public boolean request() {
        return DesktopContainerClient.sendCustomPayload(sessionId, DesktopPackets.id(ItemInspections.CHANNEL),
            ByteBuffer.allocate(Integer.BYTES).putInt(slotId).array());
    }
}
