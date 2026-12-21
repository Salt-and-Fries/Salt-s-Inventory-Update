package com.salts_inventory_update.compat.toms_storage.client;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TerminalViewTest {
    private record Item(String label, String id, long quantity) {}
    private static final Item OAK = new Item("Oak", "a:oak", 42);
    private static final Item BIRCH = new Item("Birch", "b:birch", 2);

    @Test void sharesOneProjectionAcrossRenderAndInputUntilContentQuerySortOrLanguageChanges() {
        int[] labels = {0};
        var view = new TerminalView<Item>(item -> { labels[0]++; return item.label(); }, Item::id, Item::quantity);
        var source = List.of(OAK, BIRCH);
        Object language = new Object();
        var byName = view.visible(source, "", 1, language);
        assertEquals(List.of(BIRCH, OAK), byName);
        for (int i = 0; i < 1000; i++) assertSame(byName, view.visible(source, "", 1, language));
        assertEquals(2, labels[0]);
        assertSame(byName, view.visible(source, "", 0x201, language));
        assertNotSame(byName, view.visible(source, "", 1, new Object()));
        assertEquals(4, labels[0]);
        assertEquals(List.of(OAK), view.visible(source, " OA ", 1, language));
        assertTrue(view.visible(source, "missing", 1, language).isEmpty());
        assertEquals(List.of(OAK, BIRCH), view.visible(source, "", 0, language));
        assertEquals(List.of(BIRCH, OAK), view.visible(source, "", 0x100, language));
        assertEquals(List.of(OAK, BIRCH), view.visible(source, "", 2, language));
        assertEquals(List.of(BIRCH), view.visible(List.of(BIRCH), "", 2, language));
    }

    @Test void keptSearchNeverCrossesConnectionsOrSurvivesDisabling() {
        var history = new TerminalSearchHistory();
        var first = new Object();
        var second = new Object();
        history.remember(first, "key", "a");
        assertEquals("a", history.recall(first, "key"));
        assertNull(history.recall(second, "key"));
        history.remember(second, "key", "b");
        history.remember(second, "key", null);
        assertNull(history.recall(second, "key"));
        for (int i = 0; i < 129; i++) history.remember(second, "t" + i, "test");
        assertNull(history.recall(second, "t0"));
        assertEquals("test", history.recall(second, "t128"));
    }
}
