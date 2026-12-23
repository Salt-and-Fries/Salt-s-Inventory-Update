package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.direwolf20.mininggadgets.common.containers.ModificationTableContainer", remap = false)
abstract class GadgetTableMixin implements DesktopNativeBlockSource {
    @Shadow public abstract BlockEntity getTE();

    @Override public BlockPos desktopSourcePosition() {
        return getTE().getBlockPos();
    }
}
