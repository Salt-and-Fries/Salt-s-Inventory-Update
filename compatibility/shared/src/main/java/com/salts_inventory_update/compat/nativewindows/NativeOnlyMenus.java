package com.salts_inventory_update.compat.nativewindows;

import java.util.Set;

/** Books and selectors own their full-screen lifecycle. Only physical inventories can be hosted. */
final class NativeOnlyMenus {
    private NativeOnlyMenus() { }

    static final Set<String> IDS = Set.of(
        "exposure:album", "exposure:lectern_album",
        "waystones:waystone_selection", "waystones:sharestone_selection",
        "waystones:warp_scroll_selection", "waystones:portal_scroll_selection",
        "waystones:warp_stone_selection", "waystones:portstone_selection",
        "waystones:admin_selection", "waystones:inventory_selection",
        "waystones:waystone_settings", "waystones:waystone");
}
