package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.enderio.foundation.MachineNBTKeys;
import com.enderio.enderio.foundation.attachment.ActionRange;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 8.2.15 omits (5, hidden) but reads a missing range as (7, hidden).
 * Send the actual value to every client and persist it without reinterpreting existing saves. */
@Pseudo
@Mixin(targets = "com.enderio.enderio.content.machines.niard.NiardBlockEntity", remap = false)
abstract class NiardRangeMixin {
    @Shadow public abstract ActionRange getActionRange();

    @Inject(method = "saveAdditionalSynced", at = @At("TAIL"))
    private void siu$writeDefaultRange(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (!tag.contains(MachineNBTKeys.ACTION_RANGE))
            tag.put(MachineNBTKeys.ACTION_RANGE, getActionRange().save(registries));
    }
}
