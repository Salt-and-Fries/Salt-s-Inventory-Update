package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.direwolf20.buildinggadgets2.common.containers.TemplateManagerContainer", remap = false)
abstract class GadgetManagerMixin implements DesktopNativeBlockSource {
    @Unique private BlockPos siu$manager;

    // The client constructor receives a network buffer instead of the server's block.
    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void siu$capture(int id, Inventory inventory, @Coerce Object source, CallbackInfo ci) {
        if (source instanceof BlockEntity block) siu$manager = block.getBlockPos();
    }

    @Override public BlockPos desktopSourcePosition() {
        return siu$manager;
    }
}
