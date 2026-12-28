package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import java.lang.invoke.MethodHandles;

/** Enderman Overhaul normally resets its one-shot effect while rendering hurtTime == 5.
 * A skipped HUD frame must not carry that effect over to a later, ordinary hit. */
public final class EndermanFlash {
    private EndermanFlash() {}

    public static void initialize() throws ReflectiveOperationException {
        var overlay = Class.forName("tech.alexnijjar.endermanoverhaul.client.gui.FlashOverlay", false,
                EndermanFlash.class.getClassLoader());
        var pending = MethodHandles.publicLookup().findStaticVarHandle(overlay, "shouldFlash", boolean.class);
        DesktopClientApi.onClientTick(mc -> {
            if ((boolean) pending.get() && (mc.player == null || mc.player.hurtTime < 5)) pending.set(false);
        });
    }
}
