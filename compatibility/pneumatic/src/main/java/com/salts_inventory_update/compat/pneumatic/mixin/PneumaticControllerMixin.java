package com.salts_inventory_update.compat.pneumatic.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.pneumatic.PneumaticBoard;
import me.desht.pneumaticcraft.common.hacking.secstation.ISimulationController;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import me.desht.pneumaticcraft.common.inventory.SecurityStationHackingMenu;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.common.hacking.secstation.SimulationController", remap = false)
abstract class PneumaticControllerMixin implements PneumaticBoard {
    @Unique private SecurityStationHackingMenu siu$owner;

    @Override public SecurityStationHackingMenu siu$board() { return siu$owner; }
    @Override public void siu$board(SecurityStationHackingMenu menu) { siu$owner = menu; }

    @ModifyExpressionValue(method = "tick", remap = false, require = 1, at = {
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;f_36096_:Lnet/minecraft/world/inventory/AbstractContainerMenu;")
    })
    private AbstractContainerMenu siu$simulationOwner(AbstractContainerMenu current) {
        return PneumaticBoard.active((ISimulationController) this, current);
    }
}
