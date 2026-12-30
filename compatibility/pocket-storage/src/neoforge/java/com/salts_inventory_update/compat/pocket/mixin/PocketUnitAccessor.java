package com.salts_inventory_update.compat.pocket.mixin;

import com.salts_inventory_update.compat.pocket.PocketData;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = PocketData.ROOT + "gui.PSUContainer", remap = false)
public interface PocketUnitAccessor {
    @Accessor("uuid") UUID siu$unitId();
}
