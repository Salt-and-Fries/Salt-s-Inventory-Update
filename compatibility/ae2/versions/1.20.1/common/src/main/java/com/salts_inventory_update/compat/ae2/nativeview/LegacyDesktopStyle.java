package com.salts_inventory_update.compat.ae2.nativeview;

import com.google.gson.JsonObject;

/** Align only unchanged AE2 15 defaults in an independent desktop style document. */
public final class LegacyDesktopStyle {
    private LegacyDesktopStyle() { }

    /** ExpandedAE 1.4 replaces these two native styles in loadStyleDoc. Its
     * substring match also strips the desktop path, so select the matching
     * desktop document before both independent loads on Forge. */
    public static String encodingPath(String path) {
        return switch (path) {
            case "/screens/desktop/terminals/pattern_encoding_terminal.json",
                 "/screens/desktop/wtlib/wireless_pattern_encoding_terminal.json" ->
                    com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("expandedae")
                            ? path.substring(0, path.lastIndexOf('/') + 1) + "modify_" + path.substring(path.lastIndexOf('/') + 1)
                            : path;
            default -> path;
        };
    }

    public static void prepare(JsonObject document) {
        if (!document.has("desktop")) return;
        var desktop = document.getAsJsonObject("desktop");
        // AE2 merges whole named text entries. Moving the label in JSON would
        // replace both the publisher's component and the loader-specific key.
        if (desktop.has("titlePosition") && document.has("text")) {
            var text = document.getAsJsonObject("text");
            if (text.has("dialog_title")) {
                text.getAsJsonObject("dialog_title").add("position", desktop.remove("titlePosition"));
            }
        }
        if (!document.has("widgets")) return;
        var widgets = document.getAsJsonObject("widgets");
        if (desktop.has("inventoryCut")) {
            for (int index = 0; index < 4; index++) {
                String key = "modeTabButton" + index;
                if (!widgets.has(key)) continue;
                var tab = widgets.getAsJsonObject(key);
                if (isValue(tab, "left", 173) && isValue(tab, "bottom", 170 - index * 20)
                        && isValue(tab, "width", 20) && isValue(tab, "height", index == 3 ? 22 : 20)) {
                    // Native horizontal-tab art is 22 pixels square. A 21-pixel
                    // pitch shares the joining bevel without clipping the icon.
                    tab.addProperty("width", 22);
                    tab.addProperty("height", 22);
                    tab.addProperty("bottom", desktop.get("inventoryCut").getAsInt() + 22 + (3 - index) * 21);
                }
            }
        }
        if (!widgets.has("openPriority")) return;
        var priority = widgets.getAsJsonObject("openPriority");
        boolean nativeSize = (!priority.has("width") && !priority.has("height"))
                || (isValue(priority, "width", 16) && isValue(priority, "height", 16));
        if (!isValue(priority, "left", 154) || !isValue(priority, "top", 0) || !nativeSize) return;
        // These are the reference's priority-tab bounds. Native screen documents
        // and resource-pack overrides retain their original values.
        priority.addProperty("left", 152);
        priority.addProperty("top", -5);
        priority.addProperty("width", 20);
        priority.addProperty("height", 20);
    }

    private static boolean isValue(JsonObject object, String name, int value) {
        return object.has(name) && object.get(name).getAsInt() == value;
    }
}
