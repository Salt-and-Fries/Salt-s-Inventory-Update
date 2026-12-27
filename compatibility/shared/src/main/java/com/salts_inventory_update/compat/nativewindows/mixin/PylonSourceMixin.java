package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Pylons wraps the provider and the machine slots. Bind the exact block behind both wrappers. */
@Pseudo
@Mixin(targets = "net.permutated.pylons.machines.base.AbstractPylonContainer", remap = false)
abstract class PylonSourceMixin implements DesktopNativeBlockSource {
    @Shadow @Final protected BlockPos blockPos;

    @Override public BlockPos desktopSourcePosition() { return blockPos; }
}
