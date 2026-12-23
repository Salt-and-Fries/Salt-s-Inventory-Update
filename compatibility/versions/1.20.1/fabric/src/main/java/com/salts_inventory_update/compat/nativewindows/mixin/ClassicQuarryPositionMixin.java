package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Both loaders pass a position, with extra constructor arguments on markers and placers.
 * The Forge enchantment mover has no block entity and keeps its own validity checks. */
@Pseudo
@Mixin(targets = {
    "com.yogpc.qp.machines.advpump.AdvPumpMenu",
    "com.yogpc.qp.machines.advquarry.AdvQuarryMenu",
    "com.yogpc.qp.machines.bookmover.BookMoverMenu",
    "com.yogpc.qp.machines.filler.FillerMenu",
    "com.yogpc.qp.machines.marker.ContainerMarker",
    "com.yogpc.qp.machines.mini_quarry.MiniQuarryMenu",
    "com.yogpc.qp.machines.misc.CreativeGeneratorMenu",
    "com.yogpc.qp.machines.misc.YSetterContainer",
    "com.yogpc.qp.machines.module.ContainerQuarryModule",
    "com.yogpc.qp.machines.placer.PlacerContainer",
    "com.yogpc.qp.machines.quarry.QuarryMenu",
    "com.yogpc.qp.machines.quarry.SFQuarryMenu",
    "com.yogpc.qp.machines.workbench.ContainerWorkbench"
}, remap = false)
abstract class ClassicQuarryPositionMixin implements DesktopNativeBlockSource {
    @Unique private BlockPos siu$machine;

    @ModifyVariable(method = "<init>", at = @At("RETURN"), argsOnly = true, ordinal = 0, require = 1, remap = false)
    private BlockPos siu$remember(BlockPos pos) {
        siu$machine = pos.immutable();
        return pos;
    }

    @Override public BlockPos desktopSourcePosition() { return siu$machine; }
}
