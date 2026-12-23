package com.salts_inventory_update.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class NativeDialogPathTest {
    private record Page(String name) {}
    private final Page owner = new Page("grid");
    private final Page preview = new Page("preview");
    private final Page tree = new Page("tree");
    private final Object menu = new Object();

    @Test void onlyExactLiveOwnerCanLendASession() {
        assertNull(NativeDialogPath.begin(owner, menu, menu, preview, new Page("grid"), true));
        assertNull(NativeDialogPath.begin(owner, menu, new Object(), preview, owner, true));
        assertNull(NativeDialogPath.begin(owner, menu, null, preview, owner, true));
        assertNull(NativeDialogPath.begin(owner, menu, menu, owner, owner, false));
    }

    @Test void nestedPreviewReturnsToTheSameDesktop() {
        var path = NativeDialogPath.begin(owner, menu, menu, preview, owner, true);
        assertEquals(NativeDialogPath.Change.SHOW, path.change(tree, preview));
        assertEquals(NativeDialogPath.Change.SHOW, path.change(preview, owner));
        assertEquals(NativeDialogPath.Change.RESTORE_DESKTOP, path.change(owner, null));
    }

    @Test void returningToMaximizedOwnerKeepsThePresentation() {
        var path = NativeDialogPath.begin(owner, menu, menu, preview, owner, false);
        assertEquals(NativeDialogPath.Change.SHOW, path.change(owner, null));
    }

    @Test void unrelatedOrReplacedParentEndsTheDialogScope() {
        var path = NativeDialogPath.begin(owner, menu, menu, preview, owner, false);
        assertEquals(NativeDialogPath.Change.DETACH, path.change(tree, new Page("preview")));
        assertEquals(NativeDialogPath.Change.DETACH, path.change(new Page("other server menu"), null));
        assertEquals(NativeDialogPath.Change.DETACH, path.change(null, null));
    }
}
