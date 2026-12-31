package com.salts_inventory_update.client;

import net.minecraft.nbt.TagParser;

/** Decode the per-browser desktop state using this generation's NBT accessors. */
final class ShelfWidths {
    private ShelfWidths() {}

    static void restore(DesktopWindowStateStore.WindowState saved, Iterable<RecipeShelves.Shelf> shelves) {
        var tag = saved.localState(TagParser::parseTag);
        for (var shelf : shelves) {
            shelf.requested = tag.getInt(shelf.edge.name());
            if (RecipeShelves.ATTACHED_TO_WINDOWS)
                shelf.open = !shelf.tabs.isEmpty() && tag.getBoolean(shelf.edge.name() + "Open");
        }
    }
}
