package com.salts_inventory_update.client;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import com.google.gson.JsonParser;
import com.salts_inventory_update.protocol.DesktopProtocol;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DesktopWindowStateStoreTest {
    @TempDir Path directory;

    private Path file() {
        return directory.resolve("windows.json");
    }

    private DesktopWindowStateStore store() {
        return new DesktopWindowStateStore(file(), () -> true);
    }

    private static DesktopWindowStateStore.WindowState state(int x) {
        return new DesktopWindowStateStore.WindowState(x, 3, 154, 120, true, PinMode.PINNED);
    }

    @Test
    void nestedCloseWritesOnceAndAnUnchangedSaveDoesNotRotateTheBackup() {
        var store = store();
        store.batch(() -> {
            for (int index = 0; index < 16; index++) store.save("a", "source:block:" + index, state(index));
            store.batch(() -> store.save("a", "local:inventory", state(32)));
            assertFalse(Files.exists(file()));
        });
        assertTrue(Files.isRegularFile(file()));
        store.save("a", "local:inventory", state(32));
        assertFalse(Files.exists(directory.resolve("windows.json.bak")));
        var reopened = store();
        for (int index = 0; index < 16; index++) {
            assertEquals(index, reopened.load("a", "source:block:" + index).orElseThrow().x);
            assertTrue(reopened.load("b", "source:block:" + index).isEmpty());
        }
        assertEquals(32, reopened.load("b", "local:inventory").orElseThrow().x);
    }

    @Test
    void exceptionUnwindsTheBatchAndDoesNotLoseCompletedSaves() {
        var store = store();
        assertThrows(IllegalStateException.class, () -> store.batch(() -> {
            store.save("a", "source:chest:1", state(1));
            throw new IllegalStateException("callback");
        }));
        assertEquals(1, store().load("a", "source:chest:1").orElseThrow().x);
        store.save("b", "source:chest:1", state(2));
        assertEquals(2, store().load("b", "source:chest:1").orElseThrow().x);
        assertEquals(1, store().load("a", "source:chest:1").orElseThrow().x);
    }

    @Test
    void schemaThreeRoundTripsAsAdjacencyListsAndDetachesIndirectTargets() throws IOException {
        Files.writeString(file(), """
            {"schemaVersion":3,"links":{"world":{"a":["b","a","",null,"b"],"b":["c"],"d":["c"],"e":null}}}
            """);
        var store = store();
        assertEquals(List.of("a","b","c","d"), List.copyOf(store.linkedWindowKeys("world", "a")));
        store.unlinkWindowKey("world", "c");
        var saved = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
        var world = saved.getAsJsonObject("links").getAsJsonObject("world");
        assertEquals(Set.of("a", "b"), world.keySet());
        assertEquals("a", world.getAsJsonArray("b").get(0).getAsString());
        assertTrue(store().linkedWindowKeys("world", "c").isEmpty());
        assertEquals(Set.of("a", "b"), store().linkedWindowKeys("world", "a"));
    }

    @Test
    void rejectOverflowWithoutEvictingAuthorizedLinks() {
        var store = store();
        store.batch(() -> {
            for (int i = 1; i < DesktopProtocol.MAX_LINK_NODES; i++) {
                assertTrue(store.linkWindowKeys("a", "origin", "node" + i));
            }
            assertFalse(store.linkWindowKeys("a", "origin", "extra"));
            assertFalse(store.linkWindowKeys("a", "origin", "x".repeat(DesktopProtocol.MAX_SOURCE_TEXT_LENGTH + 1)));
            assertTrue(store.linkedWindowKeys("b", "origin").isEmpty());
        });
        assertEquals(DesktopProtocol.MAX_LINK_NODES, store().linkedWindowKeys("a", "origin").size());
    }

    @Test
    void playerLayoutsShareMembershipAndAReusedItemSlotCannotInheritPeers() {
        var state = store();
        String slot = "source:automatic-item:owner:4:menu:vendor:bag";
        assertTrue(state.linkWindowKeys("world", "local:creative", slot));
        assertTrue(state.linkWindowKeys("world", slot, "source:block:minecraft:overworld:1,2,3"));
        state.useBlockGroups("world");
        assertEquals(Set.of("local:inventory", "source:block:minecraft:overworld:1,2,3"),
            store().linkedWindowKeys("world", "local:inventory"));
        assertFalse(store().grouped("world", slot));
        assertEquals("local:inventory", DesktopWindowStateStore.groupKey("local:creative"));
    }

    @Test
    void upgradeCarriesPlacementAndPeerGroupAcrossMenusButNoOldGridOrLocalState() {
        String source = "source:block:minecraft:overworld:1,2,3";
        String old = source + ":menu:minecraft:generic_9x3";
        var store = store();
        store.save("world", old, state(25));
        assertTrue(store.linkWindowKeys("world", old, "a"));
        assertTrue(store.linkWindowKeys("world", old, "b"));
        store.useBlockGroups("world");
        store = store();
        assertTrue(store.grouped("world", source));
        assertEquals(Set.of("a", "b", source), store.linkedWindowKeys("world", source));
        var placement = store.blockPlacement("world", source).orElseThrow();
        assertEquals(25, placement.x);
        assertEquals(0, placement.width);
        assertEquals(0, placement.height);
        assertEquals(state(25).pinMode(), placement.pinMode());
        assertTrue(store.blockPlacement("other", source).isEmpty());
        store.leaveWindowGroup("world", source);
        assertEquals(Set.of("a", "b"), store().linkedWindowKeys("world", "b"));
    }

    @Test
    void consecutiveUpgradesFollowTheLastMovedMenuAndNeverImportItsGridOrFilters() {
        var state = store();
        String source = "source:block:menu:world:1,-2,3";
        String first = source + ":menu:example:small";
        String second = source + ":menu:example:large";
        String next = source + ":menu:example:largest";
        state.save("world", first, state(12));
        var moved = state(84);
        moved.localState = "{filter:1}";
        state.save("world", second, moved);
        state.save("world", source + "0:menu:example:small", state(91));
        state = store();
        var placement = state.blockPlacement("world", next).orElseThrow();
        assertEquals(84, placement.x);
        assertEquals(0, placement.width);
        assertEquals(0, placement.height);
        assertEquals("{}", placement.localState);
        state.save("world", first, new DesktopWindowStateStore.WindowState(46, 10, 210, 91, false, PinMode.UNPINNED));
        placement = store().blockPlacement("world", next).orElseThrow();
        assertEquals(46, placement.x);
        assertFalse(placement.locked);
        assertEquals(PinMode.UNPINNED, placement.pinMode());
        assertEquals("{filter:1}", store().load("world", second).orElseThrow().localState);
    }

    @Test
    void grantKeysExcludeGeometrySuffixAndPreserveDimensionAndMenuNamespaces() {
        for (String source : List.of("block:menu:world:1,-2,3", "chest:minecraft:overworld:1,2,3|1,2,4")) {
            assertEquals(source, DesktopWindowStateStore.rawSourceKey("source:" + source));
            assertEquals(source, DesktopWindowStateStore.rawSourceKey("source:" + source + ":menu:menu:chest"));
        }
        assertNull(DesktopWindowStateStore.rawSourceKey("local:inventory"));
        assertEquals("custom:menu:foo", DesktopWindowStateStore.rawSourceKey("source:custom:menu:foo"));
    }

    @Test
    void unsafeSnbtNeverReachesTheVersionSpecificDecoder() {
        var window = state(1);
        for (String malformed : List.of("[}","{x:'missing}","[".repeat(65) + "]".repeat(65), "x".repeat(32769))) {
            window.localState = malformed;
            assertTrue(window.localState(text -> fail("Malformed SNBT reached decoder")).isEmpty());
        }
    }
}
