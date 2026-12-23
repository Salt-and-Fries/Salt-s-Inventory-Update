package com.salts_inventory_update.compat.nativewindows.mixin;

import org.exodusstudio.stellaris.common.blocks.entities.machines.LaboratoryBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = {
        "org.exodusstudio.stellaris.common.menus.laboratory.VaccineMenu"
}, remap = false)
public interface StellarVaccineOwner {
    @Accessor("laboratoryBlockEntity") LaboratoryBlockEntity siu$laboratory();
}
