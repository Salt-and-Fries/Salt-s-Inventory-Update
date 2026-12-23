package com.salts_inventory_update.compat.nativewindows.mixin;

import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.yogpc.qp.machine.marker.FlexibleMarkerScreen", remap = false)
public interface QuarryMarkerDeltas {
    @Accessor("diffPositions") List<?> siu$deltas();
}
