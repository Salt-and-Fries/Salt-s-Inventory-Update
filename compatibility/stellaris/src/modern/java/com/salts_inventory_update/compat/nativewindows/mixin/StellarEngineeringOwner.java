package com.salts_inventory_update.compat.nativewindows.mixin;

import org.exodusstudio.stellaris.common.blocks.entities.machines.EngineeringStationBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = {
        "org.exodusstudio.stellaris.common.menus.engineering_station.EngineUpgradeMenu",
        "org.exodusstudio.stellaris.common.menus.engineering_station.RocketStationMenu",
        "org.exodusstudio.stellaris.common.menus.engineering_station.SpaceStationPlannerMenu"
}, remap = false)
public interface StellarEngineeringOwner {
    @Accessor("blockEntity") EngineeringStationBlockEntity siu$engineeringStation();
}
