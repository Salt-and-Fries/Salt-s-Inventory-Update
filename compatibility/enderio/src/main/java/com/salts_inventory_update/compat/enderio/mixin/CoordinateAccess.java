package com.salts_inventory_update.compat.enderio.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.enderio.enderio.content.tools.coordinate_selector.CoordinateMenu", remap = false)
public interface CoordinateAccess {
    @Accessor("isPrintout") boolean siu$printout();
}
