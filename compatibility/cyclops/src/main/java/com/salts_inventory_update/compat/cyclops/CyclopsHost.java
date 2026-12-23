package com.salts_inventory_update.compat.cyclops;

/** Binds Cyclops' menu-type-only value notifications to one authenticated desktop page. */
public interface CyclopsHost {
    void siu$bindValues(int sessionId);
    void siu$releaseValues();
}
