package com.salts_inventory_update.compat.circuitry;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.OrderedFrames;
import io.netty.buffer.Unpooled;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.swedz.little_big_redstone.block.microchip.MicrochipBlockEntity;
import net.swedz.little_big_redstone.gui.microchip.MicrochipMenu;
import net.swedz.little_big_redstone.network.packet.UpdateComponentsMicrochipMenuPacket;
import net.swedz.little_big_redstone.network.packet.UpdateMicrochipMenuPacket;
import net.swedz.tesseract.neoforge.packet.CustomPacket;

/** Reuse the publisher's dirty-entry and full-board snapshots. No global
 * watchers, second world traversal or per-tick reserialization of idle chips. */
public final class BoardUpdates {
    private BoardUpdates() {}

    public static void publish(MicrochipBlockEntity source, ServerPlayer viewer, Function<Integer, CustomPacket> packet) {
        DesktopSessions.hasOpenSessionMatching(viewer, candidate -> {
            if (!(candidate instanceof MicrochipMenu menu) || menu.microchip() != source.microchip()
                    || !menu.blockPos().equals(source.getBlockPos()) || !menu.stillValid(viewer)) return false;
            var message = packet.apply(menu.containerId);
            var buffer = Unpooled.buffer(256, OrderedFrames.LIMIT);
            try {
                if (message instanceof UpdateMicrochipMenuPacket all) {
                    UpdateMicrochipMenuPacket.STREAM_CODEC.encode(buffer, all);
                } else if (message instanceof UpdateComponentsMicrochipMenuPacket changes) {
                    UpdateComponentsMicrochipMenuPacket.STREAM_CODEC.encode(buffer, changes);
                } else {
                    return false;
                }
                OrderedFrames.send(buffer.nioBuffer(), data ->
                        DesktopSessions.sendSessionPayload(viewer, menu.containerId, message.type().id(), data));
            } finally {
                buffer.release();
            }
            return true;
        });
    }
}
