package com.salts_inventory_update.compat.enderio.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.enderio.base.common.menu.CoordinateMenu", remap = false)
public interface CoordinateAccess {
    @Accessor("isPrintout") boolean siu$printout();
    @Mutable @Accessor("isPrintout") void siu$setPrintout(boolean editing);
    @Invoker("getName") String siu$name();
    @Invoker("setName") void siu$setName(String name);
}
