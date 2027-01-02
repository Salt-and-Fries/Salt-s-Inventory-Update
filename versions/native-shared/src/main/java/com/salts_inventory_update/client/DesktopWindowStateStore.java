package com.salts_inventory_update.client;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import com.salts_inventory_update.platform.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.LevelResource;

import com.salts_inventory_update.SaltsInventoryUpdate;
import com.salts_inventory_update.debug.DesktopDebug;
import com.salts_inventory_update.persistence.AtomicUtf8File;
import com.salts_inventory_update.persistence.StableStateIdentity;
import com.salts_inventory_update.protocol.BoundedLinkGraph;
import com.salts_inventory_update.protocol.DesktopProtocol;

/** Client-thread persistence. A desktop keeps its original partition through disconnect and teardown. */
final class DesktopWindowStateStore {
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(new TypeToken<BoundedLinkGraph<String>>() {}.getType(), new LinkCodec())
        .setPrettyPrinting().create();
    private static final int MAX_STATE_FILE_BYTES = 4 * 1024 * 1024;
    private static final int MAX_WORLDS = 64;
    private static final int MAX_WINDOWS_PER_WORLD = 256;
    private static final int MAX_LOCAL_STATE_LENGTH = 32 * 1024;
    private static final int MAX_LOCAL_STATE_DEPTH = 64;
    private static final int MAX_LOCAL_STATE_NODES = 4_096;
    private static final int MAX_LOCAL_STATE_DELIMITERS =
        com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.startsWith("26.") ? 4_096 : MAX_LOCAL_STATE_NODES * 4;
    private final Path path;
    private final BooleanSupplier globalPins;
    private StateFile stateFile;
    private int batchDepth;
    private boolean dirty;

    private static final class Client {
        static final DesktopWindowStateStore INSTANCE = new DesktopWindowStateStore(
            FabricLoader.getInstance().getConfigDir().resolve(SaltsInventoryUpdate.MOD_ID).resolve("desktop_window_state.json"),
            () -> SaltsInventoryConfig.get().globalPins);
    }

    static DesktopWindowStateStore client() {
        return Client.INSTANCE;
    }

    DesktopWindowStateStore(Path path, BooleanSupplier globalPins) {
        this.path = path;
        this.globalPins = globalPins;
    }

    Optional<WindowState> load(String world, String key) {
        if (!validKey(key)) return Optional.empty();
        StateFile file = stateFile();
        boolean global = usesGlobalState(key);
        if (global && file.globalWindows.containsKey(key)) return Optional.of(file.globalWindows.get(key));
        if (world == null) return Optional.empty();
        WindowState state = file.worlds.getOrDefault(world, Map.of()).get(key);
        if (global && state != null) save(world, key, state);
        return Optional.ofNullable(state);
    }

    void save(String world, String key, WindowState state) {
        if (!validKey(key)) return;
        StateFile file = stateFile();
        Map<String, WindowState> windows;
        if (usesGlobalState(key)) {
            windows = file.globalWindows;
        } else if (world != null) {
            windows = file.worlds.computeIfAbsent(world, ignored -> new LinkedHashMap<>());
            trimOldest(file.worlds, MAX_WORLDS);
        } else {
            return;
        }
        WindowState previous = windows.get(key);
        if (state.sameAs(previous)) {
            flush();
            return;
        }
        // Insertion order is persisted. An edited window is newer than a different
        // menu previously opened at the same block, even when revisiting an old tier.
        if (previous != null) windows.remove(key);
        windows.put(key, state);
        trimOldest(windows, MAX_WINDOWS_PER_WORLD);
        changed();
    }

    private static boolean validKey(String key) {
        return key != null && !key.isBlank() && key.length() <= DesktopProtocol.MAX_SOURCE_TEXT_LENGTH;
    }

    private boolean usesGlobalState(String windowKey) {
        return globalPins.getAsBoolean()
            && !windowKey.startsWith("source:block:")
            && !windowKey.startsWith("source:chest:");
    }

    /** Menu-qualified geometry keys still refer to the same physical block grant. */
    static String rawSourceKey(String key) {
        if (!key.startsWith("source:")) return null;
        String source = key.substring("source:".length());
        if (source.startsWith("block:") || source.startsWith("chest:")) {
            // A dimension or menu may itself have "menu" as its namespace.
            int suffix = source.indexOf(":menu:", source.lastIndexOf(',') + 1);
            if (suffix >= 0) return source.substring(0, suffix);
        }
        return source;
    }

    Set<String> linkedWindowKeys(String world, String key) {
        if (world == null || !validKey(key)) return Set.of();
        var graph = stateFile().links.get(world);
        if (graph == null) return Set.of();
        var connected = graph.connectedComponent(key, DesktopProtocol.MAX_LINK_NODES);
        return connected.isEmpty() ? Set.of() : Collections.unmodifiableSet(new LinkedHashSet<>(connected));
    }

    /** Link storage by physical source. Its menu can change when the player upgrades it. */
    static String groupKey(String key) {
        // Both layouts use the same authenticated player inventory on the server.
        if ("local:creative".equals(key)) return "local:inventory";
        if (key == null || !(key.startsWith("source:block:") || key.startsWith("source:chest:"))) return key;
        return "source:" + rawSourceKey(key);
    }

    void useBlockGroups(String world) {
        if (world == null) return;
        var graph = stateFile().links.get(world);
        if (graph == null) return;
        // A slot is a lease for the current item only. Do not transfer its old group
        // to the next item placed there, or split the group when removing the lease.
        boolean removed = false;
        for (String key : graph.snapshot().keySet()) {
            if (key.startsWith("source:automatic-item:")) removed |= graph.leaveGroup(key);
        }
        var old = graph.snapshot();
        if (old.keySet().stream().allMatch(key -> key.equals(groupKey(key)))) {
            if (removed) {
                if (old.isEmpty()) stateFile().links.remove(world);
                changed();
            }
            return;
        }
        var migrated = new BoundedLinkGraph<String>();
        old.forEach((key, peers) -> peers.forEach(peer -> migrated.link(groupKey(key), groupKey(peer))));
        stateFile().links.put(world, migrated);
        changed();
    }

    /** Only placement transfers across menu types. Never restore stale grid dimensions or mod data. */
    Optional<WindowState> blockPlacement(String world, String key) {
        if (world == null || !(key.startsWith("source:block:") || key.startsWith("source:chest:"))) return Optional.empty();
        String source = groupKey(key);
        var entries = stateFile().worlds.get(world);
        if (entries == null) return Optional.empty();
        String prefix = source + ":menu:";
        WindowState last = null;
        for (var entry : entries.entrySet()) {
            if (entry.getKey().equals(source) || entry.getKey().startsWith(prefix)) last = entry.getValue();
        }
        return last == null ? Optional.empty()
            : Optional.of(new WindowState(last.x, last.y, 0, 0, last.locked, last.pinMode()));
    }

    boolean grouped(String world, String key) {
        if (world == null || key == null) return false;
        var graph = stateFile().links.get(world);
        return graph != null && graph.contains(key);
    }

    void leaveWindowGroup(String world, String key) {
        if (world == null) return;
        var links = stateFile().links;
        var graph = links.get(world);
        if (graph == null || !graph.leaveGroup(key)) return;
        if (graph.nodeCount() == 0) links.remove(world);
        changed();
    }

    boolean linkWindowKeys(String world, String first, String second) {
        if (world == null || !validKey(first) || !validKey(second) || first.equals(second)) return false;
        var links = stateFile().links;
        var graph = links.computeIfAbsent(world, ignored -> new BoundedLinkGraph<>());
        if (!graph.link(first, second)) return false;
        trimOldest(links, MAX_WORLDS);
        changed();
        return true;
    }

    void unlinkWindowKey(String world, String key) {
        if (world == null) return;
        var links = stateFile().links;
        var graph = links.get(world);
        if (graph == null || !graph.detach(key)) return;
        if (graph.nodeCount() == 0) links.remove(world);
        changed();
    }

    /** Keep schema 3 as adjacency lists. Enforce the same bounds during load and live edits. */
    private static final class LinkCodec implements JsonSerializer<BoundedLinkGraph<String>>,
            JsonDeserializer<BoundedLinkGraph<String>> {
        private static final Type ADJACENCY = new TypeToken<Map<String, List<String>>>() {}.getType();

        @Override
        public JsonElement serialize(BoundedLinkGraph<String> graph, Type type, JsonSerializationContext context) {
            return context.serialize(graph.snapshot());
        }

        @Override
        public BoundedLinkGraph<String> deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
            Map<String, List<String>> entries = context.deserialize(json, ADJACENCY);
            var graph = new BoundedLinkGraph<String>();
            entries.forEach((source, targets) -> {
                if (!validKey(source) || targets == null) return;
                for (String target : targets) if (validKey(target)) graph.link(source, target);
            });
            return graph;
        }
    }

    private StateFile stateFile() {
        if (stateFile != null) {
            return stateFile;
        }

        try {
            Optional<String> contents = AtomicUtf8File.read(path, MAX_STATE_FILE_BYTES, DesktopWindowStateStore::isValidStateJson);
            StateFile loaded = contents.isEmpty() ? null : GSON.fromJson(contents.get(), StateFile.class);
            stateFile = loaded == null ? new StateFile() : loaded.normalized();
        } catch (IOException | RuntimeException | StackOverflowError exception) {
            DesktopDebug.warn("client window state load failed path={} reason={}", path, exception.toString());
            stateFile = new StateFile();
        }
        return stateFile;
    }

    /** Nested callbacks may also save windows. Commit once when the outer action unwinds. */
    void batch(Runnable action) {
        batchDepth++;
        try {
            action.run();
        } finally {
            batchDepth--;
            flush();
        }
    }

    private void changed() {
        dirty = true;
        flush();
    }

    private void flush() {
        if (!dirty || batchDepth != 0) return;
        try {
            AtomicUtf8File.write(path, GSON.toJson(stateFile), MAX_STATE_FILE_BYTES, DesktopWindowStateStore::isValidStateJson);
            dirty = false;
        } catch (IOException | RuntimeException | StackOverflowError exception) {
            DesktopDebug.warn("client window state save failed reason={}", exception.toString());
        }
    }

    private static boolean isValidStateJson(String contents) {
        try {
            StateFile parsed = GSON.fromJson(contents, StateFile.class);
            return parsed != null;
        } catch (RuntimeException | StackOverflowError ignored) {
            return false;
        }
    }

    String worldKey(Minecraft minecraft) {
        ServerData server = minecraft.getCurrentServer();
        if (server != null) {
            ServerEndpoint endpoint = ServerEndpoint.parse(server.ip);
            if (endpoint == null) return null;
            return migrateLegacyState(StableStateIdentity.server(endpoint.host(), endpoint.port()), "server:" + server.ip);
        }
        var singleplayer = minecraft.getSingleplayerServer();
        if (singleplayer == null) return null;
        return migrateLegacyState(StableStateIdentity.singleplayer(singleplayer.getWorldPath(LevelResource.ROOT)),
            "singleplayer:" + singleplayer.getWorldData().getLevelName());
    }

    private String migrateLegacyState(Optional<String> identity, String legacyKey) {
        if (identity.isEmpty()) return null;
        String key = identity.get();
        StateFile file = stateFile();
        var legacyWorld = file.worlds.remove(legacyKey);
        if (legacyWorld != null) {
            var windows = file.worlds.computeIfAbsent(key, ignored -> new LinkedHashMap<>());
            legacyWorld.forEach(windows::putIfAbsent);
            trimOldest(windows, MAX_WINDOWS_PER_WORLD);
        }
        var legacyLinks = file.links.remove(legacyKey);
        if (legacyLinks != null) {
            var links = file.links.computeIfAbsent(key, ignored -> new BoundedLinkGraph<>());
            legacyLinks.snapshot().forEach((source, targets) -> targets.forEach(target -> links.link(source, target)));
        }
        if (legacyWorld != null || legacyLinks != null) changed();
        return key;
    }

    private static boolean hasSafeSnbtStructure(String value) {
        char[] containers = new char[MAX_LOCAL_STATE_DEPTH];
        int depth = 0;
        int nodes = 1;
        int delimiters = 0;
        char quote = 0;
        boolean escaped = false;
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if (quote != 0) {
                if (escaped) {
                    escaped = false;
                } else if (current == '\\') {
                    escaped = true;
                } else if (current == quote) {
                    quote = 0;
                }
                continue;
            }
            if (current == '\'' || current == '"') {
                quote = current;
                continue;
            }
            if (current == '{' || current == '[') {
                if (depth >= MAX_LOCAL_STATE_DEPTH || ++nodes > MAX_LOCAL_STATE_NODES) {
                    return false;
                }
                containers[depth++] = current;
                delimiters++;
            } else if (current == '}' || current == ']') {
                char expected = current == '}' ? '{' : '[';
                if (depth == 0 || containers[--depth] != expected) {
                    return false;
                }
                delimiters++;
            } else if (current == ',') {
                if (++nodes > MAX_LOCAL_STATE_NODES) {
                    return false;
                }
                delimiters++;
            } else if (current == ':') {
                delimiters++;
            }
            if (delimiters > MAX_LOCAL_STATE_DELIMITERS) {
                return false;
            }
        }
        return quote == 0 && !escaped && depth == 0;
    }

    private record ServerEndpoint(String host, int port) {
        private static ServerEndpoint parse(String address) {
            if (address == null) {
                return null;
            }
            String value = address.trim();
            if (value.isEmpty()) {
                return null;
            }
            String host = value;
            int port = 25565;
            if (value.startsWith("[")) {
                int end = value.indexOf(']');
                if (end <= 1) {
                    return null;
                }
                host = value.substring(1, end);
                if (end + 1 < value.length()) {
                    if (value.charAt(end + 1) != ':') {
                        return null;
                    }
                    port = parsePort(value.substring(end + 2));
                }
            } else {
                int firstColon = value.indexOf(':');
                int lastColon = value.lastIndexOf(':');
                if (firstColon > 0 && firstColon == lastColon) {
                    host = value.substring(0, firstColon);
                    port = parsePort(value.substring(firstColon + 1));
                }
            }
            return host.isBlank() || port < 1 ? null : new ServerEndpoint(host, port);
        }

        private static int parsePort(String value) {
            try {
                int parsed = Integer.parseInt(value);
                return parsed >= 1 && parsed <= 65_535 ? parsed : -1;
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }
    }

    @FunctionalInterface
    interface TagDecoder {
        CompoundTag parse(String text) throws com.mojang.brigadier.exceptions.CommandSyntaxException;
    }

    static final class WindowState {
        int x;
        int y;
        int width;
        int height;
        boolean locked = true;
        String pinMode = PinMode.UNPINNED.name();
        String localState = "{}";

        WindowState() {
        }

        WindowState(int x, int y, int width, int height, boolean locked, PinMode pinMode) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.locked = locked;
            this.pinMode = pinMode.name();
        }

        PinMode pinMode() {
            try {
                // Retain the position of an old ghost pin as an ordinary pin.
                return "GHOST_PINNED".equals(this.pinMode) ? PinMode.PINNED : PinMode.valueOf(this.pinMode);
            } catch (IllegalArgumentException | NullPointerException ignored) {
                return PinMode.UNPINNED;
            }
        }

        boolean sameAs(WindowState other) {
            return other != null && x == other.x && y == other.y && width == other.width && height == other.height
                && locked == other.locked && java.util.Objects.equals(pinMode, other.pinMode)
                && java.util.Objects.equals(localState, other.localState);
        }

        CompoundTag localState(TagDecoder decoder) {
            if (this.localState == null || this.localState.isBlank() || this.localState.length() > MAX_LOCAL_STATE_LENGTH
                || !hasSafeSnbtStructure(this.localState)) {
                return new CompoundTag();
            }

            try {
                return decoder.parse(this.localState);
            } catch (Exception | StackOverflowError exception) {
                DesktopDebug.warn("client window local state parse failed reason={}", exception.toString());
                return new CompoundTag();
            }
        }

        void localState(CompoundTag tag) {
            try {
                String encoded = tag == null || tag.isEmpty() ? "{}" : tag.toString();
                this.localState = encoded.length() <= MAX_LOCAL_STATE_LENGTH && hasSafeSnbtStructure(encoded)
                    ? encoded
                    : "{}";
            } catch (RuntimeException | StackOverflowError exception) {
                DesktopDebug.warn("client window local state encode failed reason={}", exception.toString());
                this.localState = "{}";
            }
        }
    }

    private static final class StateFile {
        int schemaVersion = 3;
        Map<String, WindowState> globalWindows = new LinkedHashMap<>();
        Map<String, Map<String, WindowState>> worlds = new LinkedHashMap<>();
        Map<String, BoundedLinkGraph<String>> links = new LinkedHashMap<>();

        private StateFile normalized() {
            schemaVersion = 3;
            if (globalWindows == null) globalWindows = new LinkedHashMap<>();
            if (worlds == null) worlds = new LinkedHashMap<>();
            if (links == null) links = new LinkedHashMap<>();
            worlds.values().removeIf(java.util.Objects::isNull);
            links.values().removeIf(graph -> graph == null || graph.nodeCount() == 0);
            trimOldest(worlds, MAX_WORLDS);
            trimOldest(links, MAX_WORLDS);
            normalizeWindows(globalWindows);
            worlds.values().forEach(StateFile::normalizeWindows);
            return this;
        }

        private static void normalizeWindows(Map<String, WindowState> windows) {
            windows.entrySet().removeIf(window -> !validKey(window.getKey()) || window.getValue() == null);
            trimOldest(windows, MAX_WINDOWS_PER_WORLD);
        }
    }

    private static <K, V> void trimOldest(Map<K, V> values, int maximumSize) {
        while (values.size() > maximumSize) {
            var iterator = values.keySet().iterator();
            if (!iterator.hasNext()) {
                return;
            }
            iterator.next();
            iterator.remove();
        }
    }
}
