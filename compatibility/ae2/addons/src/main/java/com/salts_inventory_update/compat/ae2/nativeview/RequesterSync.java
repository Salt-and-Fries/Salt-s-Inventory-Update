package com.salts_inventory_update.compat.ae2.nativeview;

import static com.salts_inventory_update.compat.ae2.nativeview.AddonFields.optionalField;
import static com.salts_inventory_update.compat.ae2.nativeview.RequesterAccess.invoke;

import appeng.api.networking.IGrid;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;

/** ME Requester's native terminal indexes references by id and caches their name, order and size. */
final class RequesterSync {
    private record Owner(long id, String name, long order, int count) {}

    private static final Map<AEBaseMenu, Map<Owner, CompoundTag>> LAST =
            Collections.synchronizedMap(new WeakHashMap<>());

    private RequesterSync() {}

    static boolean canEdit(AEBaseMenu menu, long id, int slot) {
        if (slot < 0) return false;
        var tracker = invoke(menu, "getRequestTracker", id);
        if (tracker == null || ((Number) invoke(tracker, "getId")).longValue() != id
                || slot >= ((Number) invoke(invoke(tracker, "getServer"), "size")).intValue()) return false;
        if (optionalField(menu, "requestTracker") == tracker) return true;

        // The terminal's id map is a cache from the previous broadcast. A requester may have
        // lost its channel or left this grid between drawing the row and receiving the click.
        if (!(invoke(menu, "getGrid") instanceof IGrid grid)) return false;
        var owners = (Map<?, ?>) AddonFields.field(menu, "byRequester");
        for (Object machine : grid.getActiveMachines(requesterType())) {
            if (owners.get(machine) == tracker) return true;
        }
        return false;
    }

    private static Class<?> requesterType() {
        try {
            return Class.forName("com.almostreliable.merequester.requester.RequesterBlockEntity");
        } catch (ClassNotFoundException failure) {
            throw new IllegalStateException("Missing ME Requester block entity for an open terminal", failure);
        }
    }

    static void update(DesktopServerSessionContext<AEBaseMenu, ?> context, Function<Object, CompoundTag> serialize) {
        var menu = context.menu();
        var current = new LinkedHashMap<Owner, CompoundTag>();
        var own = optionalField(menu, "requestTracker");
        if (own != null) snapshot(own, current, serialize);
        // A disconnected terminal skips the addon's broadcast and retains its old maps.
        // Publish an empty view until the host is active again. Direct block edits stay local.
        if (optionalField(menu, "byId") instanceof Map<?, ?> trackers && invoke(menu, "getGrid") != null) {
            for (var tracker : trackers.values()) snapshot(tracker, current, serialize);
        }

        // Clearing the native list clamps the scrollbar to zero and replaces active row fields.
        // New ids can be added in place. A removed or redefined id needs a fresh client list.
        var previous = LAST.get(menu);
        boolean reset = previous == null || !current.keySet().containsAll(previous.keySet());
        if (!reset && current.equals(previous)) return;

        // Validate all changed packets before sending any part of this update. Each owner has
        // its own size budget, including when the network exceeds one window payload.
        var packets = new ArrayList<byte[]>();
        if (reset) {
            var clear = new CompoundTag();
            clear.putBoolean("reset", true);
            packets.add(encode(clear));
        }
        for (var entry : current.entrySet()) {
            var owner = entry.getKey();
            var data = entry.getValue();
            if (!reset && data.equals(previous.get(owner))) continue;
            var row = new CompoundTag();
            row.putLong("id", owner.id());
            row.put("data", data);
            var entries = new ListTag();
            entries.add(row);
            var packet = new CompoundTag();
            packet.put("entries", entries);
            packets.add(encode(packet));
        }
        for (var packet : packets) context.sendToClient(RequesterDesktop.SYNC, packet);
        LAST.put(menu, current);
    }

    private static void snapshot(Object tracker, Map<Owner, CompoundTag> current, Function<Object, CompoundTag> serialize) {
        var manager = invoke(tracker, "getServer");
        var owner = new Owner(((Number) invoke(tracker, "getId")).longValue(),
                (String) invoke(tracker, "getName"), ((Number) invoke(tracker, "getSortBy")).longValue(),
                ((Number) invoke(manager, "size")).intValue());
        var data = serialize.apply(manager);
        data.putString("unique_name", owner.name());
        data.putLong("sort_by", owner.order());
        data.putInt("request_count", owner.count());
        current.put(owner, data);
    }

    private static byte[] encode(CompoundTag packet) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeNbt(packet);
            if (buffer.readableBytes() > 32768)
                throw new IllegalStateException("Native requester data exceeds window payload limit");
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return bytes;
        } finally {
            buffer.release();
        }
    }
}
