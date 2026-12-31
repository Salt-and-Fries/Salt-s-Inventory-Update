package com.salts_inventory_update.server;

import com.salts_inventory_update.protocol.BoundedLinkGraph;
import com.salts_inventory_update.protocol.DesktopProtocol;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

/** Only server-observed menu and block IDs survive logout. No tokens, menus or world references. */
final class DesktopLinkData extends SavedData {
    private static final Factory<DesktopLinkData> FACTORY = new Factory<>(
        () -> new DesktopLinkData(new CompoundTag()),
        (tag, registries) -> new DesktopLinkData(tag.getCompound("players")), null);
    private final CompoundTag players;

    private DesktopLinkData(CompoundTag players) {
        this.players = players;
    }

    private static DesktopLinkData world(ServerPlayer player) {
        return player.serverLevel().getServer().overworld().getDataStorage()
            .computeIfAbsent(FACTORY, "salts_inventory_update_links");
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("players", players.copy());
        return tag;
    }

    record Source(ResourceLocation menu, List<String> blocks) {}

    static Source source(ServerPlayer player, String key) {
        var entry = world(player).players.getCompound(player.getStringUUID()).getCompound(key);
        var menu = ResourceLocation.tryParse(entry.getString("menu"));
        var blocks = entry.getList("blocks", Tag.TAG_STRING);
        if (menu == null || blocks.isEmpty() || blocks.size() > 2) return null;
        return new Source(menu, blocks.stream().map(Tag::getAsString).toList());
    }

    static void load(ServerPlayer player, BoundedLinkGraph<String> links) {
        links.clear();
        var nodes = world(player).players.getCompound(player.getStringUUID());
        if (nodes.size() > DesktopProtocol.MAX_LINK_NODES) return;
        for (String key : nodes.getAllKeys()) {
            for (var peer : nodes.getCompound(key).getList("peers", Tag.TAG_STRING)) {
                String other = peer.getAsString();
                if (nodes.contains(other) && key.compareTo(other) < 0) links.link(key, other);
            }
        }
    }

    static void store(ServerPlayer player, BoundedLinkGraph<String> links, Set<String> playerNodes,
            Function<String, Source> live) {
        var data = world(player);
        String id = player.getStringUUID();
        var previous = data.players.getCompound(id);
        var nodes = new CompoundTag();
        var edges = links.snapshot();
        for (String key : edges.keySet()) {
            var entry = new CompoundTag();
            if (!playerNodes.contains(key)) {
                var source = live.apply(key);
                if (source == null) {
                    if (!previous.contains(key)) continue;
                    entry = previous.getCompound(key).copy();
                } else {
                    entry.putString("menu", source.menu().toString());
                    var blocks = new ListTag();
                    for (String block : source.blocks()) blocks.add(StringTag.valueOf(block));
                    entry.put("blocks", blocks);
                }
            }
            nodes.put(key, entry);
        }
        var durable = durableEdges(edges, nodes.getAllKeys());
        for (String key : Set.copyOf(nodes.getAllKeys())) {
            var adjacent = durable.get(key);
            if (adjacent == null) {
                nodes.remove(key);
                continue;
            }
            var peers = new ListTag();
            for (String peer : adjacent) peers.add(StringTag.valueOf(peer));
            nodes.getCompound(key).put("peers", peers);
        }
        if (nodes.isEmpty()) data.players.remove(id);
        else data.players.put(id, nodes);
        data.setDirty();
    }

    /** Project each group onto its persistent members without making a temporary
     * entity or item a reopenable source, or splitting the group it joined. */
    private static Map<String, Set<String>> durableEdges(Map<String, Set<String>> edges, Set<String> durable) {
        if (durable.size() == edges.size()) return edges;
        var projected = new BoundedLinkGraph<String>();
        edges.forEach((key, peers) -> peers.forEach(peer -> projected.link(key, peer)));
        for (String key : edges.keySet()) {
            if (!durable.contains(key)) projected.leaveGroup(key);
        }
        return projected.snapshot();
    }
}
