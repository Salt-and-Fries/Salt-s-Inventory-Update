package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserCategory;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import java.util.WeakHashMap;
import org.jspecify.annotations.Nullable;

/** JEI's category icon is optional. Match its station, then title fallback.
 * Keep the station lookup out of the render loop without retaining closed tabs. */
final class JeiCategoryIcons {
    record Fallback(@Nullable RecipeBrowserEntry station, String label) {}

    private final WeakHashMap<RecipeBrowserCategory, Fallback> fallbacks = new WeakHashMap<>();

    Fallback fallback(RecipeBrowserAccess access, RecipeBrowserCategory category) {
        var cached = fallbacks.get(category);
        if (cached != null) return cached;
        var result = resolve(category.title().getString(), access.craftingStations(category));
        fallbacks.put(category, result);
        return result;
    }

    static Fallback resolve(String title, java.util.List<RecipeBrowserEntry> stations) {
        if (!stations.isEmpty()) return new Fallback(stations.get(0), "");
        int end = title.offsetByCodePoints(0, Math.min(2, title.codePointCount(0, title.length())));
        return new Fallback(null, end == 0 ? "?" : title.substring(0, end));
    }
}
