package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopHotbarChord;
import com.salts_inventory_update.compat.ResourceIds;
import net.minecraft.core.registries.BuiltInRegistries;

/** The Forge wand cycles light on C, also the default Character and Save Hotbar binding. */
public final class CrystalixControls {
    private CrystalixControls() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> {
            var wand = BuiltInRegistries.ITEM.getOptional(ResourceIds.of("crystalix", "crystalix_wand")).orElse(null);
            if (wand == null) return;
            for (var key : client.options.keyMappings) {
                if (!key.getName().startsWith("key.crystalix.cycle_")) continue;
                DesktopHotbarChord.reserveToggle(toggle -> client.screen == null && key.same(toggle)
                        && client.player != null && (client.player.getMainHandItem().is(wand)
                        || client.player.getOffhandItem().is(wand)));
            }
        });
    }
}
