package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ClassicPipeNetwork;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The cache flag is cleared once per throttled refresh, even with no vanilla observers. */
@Pseudo
@Mixin(targets = "jagm.classicpipes.util.PipeNetwork", remap = false)
abstract class ClassicPipeNetworkMixin implements ClassicPipeNetwork.Revisions {
    @Unique private long siu$revision;

    @Override public long siu$pipeRevision() { return siu$revision; }

    @Inject(method = "tick", at = @At(value = "FIELD",
            target = "Ljagm/classicpipes/util/PipeNetwork;cacheChanged:Z", opcode = Opcodes.PUTFIELD))
    private void siu$flushed(CallbackInfo ci) { siu$revision++; }
}
