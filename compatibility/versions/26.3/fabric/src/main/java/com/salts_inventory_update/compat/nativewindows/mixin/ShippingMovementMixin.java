package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Both carriers run their own physics on both sides, like a vanilla falling
 * block. In 26.3 this requires an explicit simulation type. The publisher
 * still creates carriers, drops loot and discards them only on the server. */
@Pseudo
@Mixin(targets = {
        "net.blay09.mods.farmingforblockheads.entity.ShippingBalloonEntity",
        "net.blay09.mods.farmingforblockheads.entity.FallingShippingCrateEntity"
}, remap = false)
abstract class ShippingMovementMixin extends Entity {
    protected ShippingMovementMixin(EntityType<?> type, Level level) { super(type, level); }

    @Override public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }
}
