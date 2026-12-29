package com.salts_inventory_update.client;

import net.minecraft.nbt.TagParser;

/** Decode the per-browser desktop state using this generation's NBT accessors. */
final class ShelfWidths {
    private ShelfWidths() {}

    static void restore(DesktopWindowStateStore.WindowState saved, Iterable<RecipeShelves.Shelf> shelves) {
        var tag = saved.localState(TagParser::parseCompoundFully);
        for (var shelf : shelves) shelf.requested = tag.getIntOr(shelf.edge.name(), 0);
    }
}
