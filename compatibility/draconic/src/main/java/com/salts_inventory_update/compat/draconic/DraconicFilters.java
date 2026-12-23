package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataOutput;
import com.brandon3055.brandonscore.lib.entityfilter.EntityFilter;
import com.brandon3055.brandonscore.lib.entityfilter.FilterAdults;
import com.brandon3055.brandonscore.lib.entityfilter.FilterBase;
import com.brandon3055.brandonscore.lib.entityfilter.FilterEntity;
import com.brandon3055.brandonscore.lib.entityfilter.FilterGroup;
import com.brandon3055.brandonscore.lib.entityfilter.FilterHostile;
import com.brandon3055.brandonscore.lib.entityfilter.FilterItem;
import com.brandon3055.brandonscore.lib.entityfilter.FilterPlayer;
import com.brandon3055.brandonscore.lib.entityfilter.FilterTamed;
import com.brandon3055.brandonscore.lib.entityfilter.FilterType;
import com.brandon3055.draconicevolution.inventory.DETileMenu;
import com.brandon3055.draconicevolution.inventory.EntityDetectorMenu;
import com.brandon3055.draconicevolution.inventory.GrinderMenu;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import io.netty.buffer.Unpooled;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * BC's menu-independent editor normally sends a block address and an entire
 * subtree, including item stacks, to the server. A desktop edit is scoped to
 * the active tile, one node and its editable fields. Reconstruct BC's packet
 * using the current server children and the real cursor or existing sample.
 */
public final class DraconicFilters {
    public static final int ADD = 0, REMOVE = 1, EDIT = 2, CLEAR = 3;
    private static final int HEADER = 7;
    private static final int COPY_CURSOR = 64, KEEP_SAMPLE = 128;
    private static final FilterType[] TYPES = FilterType.values();

    private DraconicFilters() {}

    static @Nullable EntityFilter filter(DETileMenu<?> menu) {
        if (menu instanceof EntityDetectorMenu detector) return detector.tile.entityFilter;
        if (menu instanceof GrinderMenu grinder) return grinder.tile.entityFilter;
        return null;
    }

    static byte[] request(int action, int id, @Nullable FilterType type, @Nullable FilterBase node, ItemStack cursor) {
        int flags = 0;
        String text = "";
        if (node instanceof FilterGroup group) flags = group.isAndGroup() ? 1 : 0;
        else if (node instanceof FilterHostile hostile) flags = hostile.isWhitelistHostile() ? 1 : 0;
        else if (node instanceof FilterTamed tamed)
            flags = (tamed.isWhitelistTamed() ? 1 : 0) | (tamed.isIncludeTamable() ? 2 : 0);
        else if (node instanceof FilterAdults adults)
            flags = (adults.isWhitelistAdults() ? 1 : 0) | (adults.isIncludeNonAgeable() ? 2 : 0);
        else if (node instanceof FilterPlayer player) {
            flags = player.isWhitelistPlayers() ? 1 : 0;
            text = player.getPlayerName();
        } else if (node instanceof FilterEntity entity) {
            flags = entity.isWhitelistEntity() ? 1 : 0;
            text = entity.getEntityName();
        } else if (node instanceof FilterItem item) {
            flags = (item.isWhitelistMode() ? 1 : 0) | (item.isTagMode() ? 2 : 0)
                    | (item.isFuzzyMatch() ? 4 : 0) | (item.isMatchCount() ? 8 : 0)
                    | (item.isFilterBlocks() ? 16 : 0) | (item.isFilterItems() ? 32 : 0);
            var sample = item.getFilterStack();
            if (!sample.isEmpty()) flags |= ItemStack.matches(sample, cursor) ? COPY_CURSOR : KEEP_SAMPLE;
            text = item.getTagString();
        }
        var bytes = text.getBytes(StandardCharsets.UTF_8);
        return ByteBuffer.allocate(HEADER + bytes.length).put((byte) action).putInt(id)
                .put((byte) (type == null ? 0 : type.ordinal())).put((byte) flags).put(bytes).array();
    }

    static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof DETileMenu<?> menu) || !DraconicMachines.active(context, menu)) return;
        var filter = filter(menu);
        var data = context.data();
        if (filter == null || data.length < HEADER || data.length > HEADER + 1024) return;
        int action = data[0];
        int id = ByteBuffer.wrap(data).getInt(1);
        int index = Byte.toUnsignedInt(data[5]);
        if (index >= TYPES.length) return;
        var type = TYPES[index];
        var node = filter.getNode(id);
        var buffer = Unpooled.buffer();
        try {
            var out = DraconicVersion.request(buffer, context.player());
            out.writeByte(action);
            switch (action) {
                case ADD -> {
                    if (!(node instanceof FilterGroup) || !filter.isFilterAllowed(type)
                            || filter.nodeMap.size() > filter.maxFilters) return;
                    out.writeEnum(type);
                    out.writeVarInt(id);
                }
                case REMOVE -> {
                    if (node == null || node == filter || node.getParent() == null) return;
                    out.writeVarInt(id);
                }
                case EDIT -> {
                    if (node == null || node.getType() != type || node.getNodeId() != id) return;
                    out.writeVarInt(id);
                    if (!edit(out, node, Byte.toUnsignedInt(data[6]),
                            new String(data, HEADER, data.length - HEADER, StandardCharsets.UTF_8), context)) return;
                }
                case CLEAR -> { /* BC clears its own tree and marks it dirty. */ }
                default -> { return; }
            }
            filter.receivePacketFromClient(out);
            context.broadcastChanges();
        } finally {
            buffer.release();
        }
    }

    private static boolean edit(MCDataOutput out, FilterBase node, int flags, String text,
                                DesktopServerPayloadContext<AbstractContainerMenu> context) {
        // The root has its own prefix before the normal FilterGroup data.
        // BC reads allowed types only on clients. Existing restrictions and
        // child data always come from the authoritative server tree.
        if (node instanceof EntityFilter root) {
            if (root.fixedAndLogic) return false;
            out.writeBoolean(root.fixedAndLogic);
            out.writeVarInt(0);
        }
        out.writeVarInt(node.getNodeId());
        out.writeBoolean((flags & 1) != 0);
        if (node instanceof FilterGroup group) {
            var children = group.getSubNodeMap();
            out.writeVarInt(children.size());
            for (var child : children.values()) {
                out.writeByte(child.getType().index);
                child.serializeMCD(out);
            }
        } else if (node instanceof FilterTamed || node instanceof FilterAdults) {
            out.writeBoolean((flags & 2) != 0);
        } else if (node instanceof FilterPlayer) {
            out.writeString(text);
            out.writeString(""); // BC resets the cached UUID on a name edit.
        } else if (node instanceof FilterEntity) {
            out.writeString(text);
        } else if (node instanceof FilterItem item) {
            if ((flags & (COPY_CURSOR | KEEP_SAMPLE)) == (COPY_CURSOR | KEEP_SAMPLE)) return false;
            var sample = (flags & COPY_CURSOR) != 0 ? context.carriedStack()
                    : (flags & KEEP_SAMPLE) != 0 ? item.getFilterStack() : ItemStack.EMPTY;
            if ((flags & COPY_CURSOR) != 0 && sample.isEmpty()) return false;
            out.writeString(text);
            out.writeBoolean((flags & 2) != 0);
            out.writeItemStack(sample);
            out.writeBoolean((flags & 4) != 0);
            out.writeBoolean((flags & 8) != 0);
            out.writeBoolean((flags & 16) != 0);
            out.writeBoolean((flags & 32) != 0);
        } else if (!(node instanceof FilterHostile)) return false;
        return true;
    }
}
