package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.QuarryMenus;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = {
    "com.yogpc.qp.machine.advquarry.AdvQuarryContainer",
    "com.yogpc.qp.machine.advpump.AdvPumpContainer",
    "com.yogpc.qp.machine.marker.MarkerContainer",
    "com.yogpc.qp.machine.misc.YSetterContainer",
    "com.yogpc.qp.machine.module.ModuleContainer",
    "com.yogpc.qp.machine.mover.MoverContainer",
    "com.yogpc.qp.machine.placer.PlacerContainer",
    "com.yogpc.qp.machine.quarry.SolidFuelQuarryMenu",
    "com.yogpc.qp.machine.storage.DebugStorageContainer",
    "com.yogpc.qp.fabric.machine.quarry.QuarryMenuFabric"
}, remap = false)
abstract class QuarryOwnerMixin implements QuarryMenus.Owner {
    @Unique private @Nullable BlockPos siu$position;

    @Override public void siu$quarryPosition(BlockPos pos) { siu$position = pos.immutable(); }
    @Override public @Nullable BlockPos desktopSourcePosition() { return siu$position; }
}
