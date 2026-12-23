package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.screen.BaseScreen;

/** Owned directly by the client menu. No global map can retain a closed world. */
public interface ClassicView {
    BaseScreen<?> siu$classicScreen();
    void siu$classicScreen(BaseScreen<?> screen);
    Object siu$classicParameter(Object key);
    void siu$classicParameter(Object key, Object value);
}
