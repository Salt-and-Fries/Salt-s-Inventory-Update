package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.world.SimpleContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = {
        "com.st0x0ef.stellaris.common.entities.vehicles.RocketEntity",
        "com.st0x0ef.stellaris.common.entities.vehicles.LanderEntity",
        "com.st0x0ef.stellaris.common.entities.vehicles.RoverEntity"
}, remap = false)
public interface StellarVehicleInventory {
    @Accessor("inventory") SimpleContainer siu$cargo();
}
