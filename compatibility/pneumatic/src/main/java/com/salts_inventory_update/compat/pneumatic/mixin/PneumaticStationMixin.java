package com.salts_inventory_update.compat.pneumatic.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.pneumatic.PneumaticBoard;
import me.desht.pneumaticcraft.common.hacking.secstation.ISimulationController;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {
        "me.desht.pneumaticcraft.common.block.entity.SecurityStationBlockEntity",
        "me.desht.pneumaticcraft.common.block.entity.utility.SecurityStationBlockEntity"
}, remap = false)
abstract class PneumaticStationMixin {
    @Shadow(remap = false) private ISimulationController simulationController;

    @ModifyExpressionValue(method = "tickCommonPre", remap = false, require = 1, at = {
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;f_36096_:Lnet/minecraft/world/inventory/AbstractContainerMenu;")
    })
    private AbstractContainerMenu siu$stationOwner(AbstractContainerMenu current) {
        return PneumaticBoard.active(simulationController, current);
    }
}
