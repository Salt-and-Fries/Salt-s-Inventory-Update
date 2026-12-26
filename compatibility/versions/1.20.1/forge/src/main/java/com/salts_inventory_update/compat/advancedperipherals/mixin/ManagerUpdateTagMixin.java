package com.salts_inventory_update.compat.advancedperipherals.mixin;

import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "de.srendi.advancedperipherals.common.blocks.base.PeripheralBlockEntity", remap = false)
abstract class ManagerUpdateTagMixin {
    // 1.20.1 drops empty tags from block updates. Keep an explicit clear in the update only,
    // leaving persistent NBT and every other peripheral's packets unchanged.
    @Inject(method = {"getUpdateTag", "m_5995_"}, at = @At("RETURN"), remap = false)
    private void siu$includeOwnerClear(CallbackInfoReturnable<CompoundTag> ci) {
        if (!ManagerSyncPlugin.MANAGER.equals(getClass().getName())) return;
        var tag = ci.getReturnValue();
        if (!tag.hasUUID("ownerId")) tag.putBoolean(ManagerSyncPlugin.CLEARED, true);
    }
}
