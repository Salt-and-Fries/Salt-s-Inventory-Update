package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityLog;
import java.util.Map;

/** Chat can render another frame after JEI stops. A drawable belongs to exactly one JEI runtime. */
final class SharedRecipeChat {
    private SharedRecipeChat() {}

    static void releaseLayouts() {
        if (!DesktopEnvironment.isModLoaded("justenoughrecipesharing")) return;
        try {
            // Recipe Sharing has no lifecycle API. Missing UUIDs already use its normal eviction path.
            var type = Class.forName("com.ultramega.justenoughrecipesharing.client.ClientRecipeShareManager");
            var cache = type.getDeclaredField("DRAWABLES");
            cache.setAccessible(true);
            ((Map<?, ?>) cache.get(null)).clear();
        } catch (ReflectiveOperationException | ClassCastException error) {
            CompatibilityLog.warn("Could not release Recipe Sharing chat layouts at JEI shutdown: {}", error.toString());
        }
    }
}
