package com.salts_inventory_update.api.client.desktop;

import net.minecraft.world.item.CreativeModeTab;

/**
 * A snapshot of the built-in creative category. Coordinates are the top-left of
 * the first visible item in desktop GUI units. Rows are zero-based across the
 * entire category. Obtain a new snapshot after changing the contents or scroll.
 */
public record DesktopCreativeGrid(CreativeModeTab tab, int x, int y, int columns, int visibleRows,
                                  int firstRow, int maxScrollRow) {}
