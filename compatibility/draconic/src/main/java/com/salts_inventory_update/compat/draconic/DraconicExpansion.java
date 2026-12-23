package com.salts_inventory_update.compat.draconic;

/** Mirror the provider's expansion bit into the menu's layout snapshot without
 * retaining a screen, CCL widget tree or player in a global lookup table. */
public interface DraconicExpansion {
    boolean siu$expanded();

    interface Layout extends DraconicExpansion {
        void siu$expanded(boolean expanded);
    }
}
