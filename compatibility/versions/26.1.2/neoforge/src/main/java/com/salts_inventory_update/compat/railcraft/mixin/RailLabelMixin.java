package com.salts_inventory_update.compat.railcraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The 26.1.2 port still passes the old opaque RGB label value. Preserve
 * authored content, live numbers, positions and translations in ARGB. */
@Pseudo
@Mixin(targets = {
        "mods.railcraft.client.gui.screen.inventory.detector.LocomotiveDetectorScreen",
        "mods.railcraft.client.gui.screen.inventory.detector.TankDetectorScreen",
        "mods.railcraft.client.gui.screen.inventory.HobbyistSteamEngineScreen",
        "mods.railcraft.client.gui.screen.inventory.RoutingDetectorScreen",
        "mods.railcraft.client.gui.screen.inventory.RoutingTrackScreen",
        "mods.railcraft.client.gui.screen.inventory.SteamEngineScreen",
        "mods.railcraft.client.gui.screen.inventory.SteamTurbineScreen",
        "mods.railcraft.client.gui.screen.inventory.SwitchTrackRouterScreen",
        "mods.railcraft.client.gui.screen.inventory.TrackUndercutterScreen"
}, remap = false)
abstract class RailLabelMixin {
    @ModifyConstant(method = "extractLabels", constant = @Constant(intValue = 0x404040), require = 0)
    private int siu$labelAlpha(int rgb) {
        return 0xff000000 | rgb;
    }
}
