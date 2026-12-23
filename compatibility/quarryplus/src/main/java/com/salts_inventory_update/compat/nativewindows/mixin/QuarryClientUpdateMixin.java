package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.QuarryUpdates;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** A replacement's initial update may reach the client before the new block.
 * In that case use the publisher's existing missing-block path. */
@Pseudo
@Mixin(targets = "com.yogpc.qp.packet.ClientSyncMessage", remap = false)
abstract class QuarryClientUpdateMixin {
    @Shadow @Final private CompoundTag tag;

    @ModifyVariable(method = "onReceive", at = @At("STORE"), ordinal = 0, require = 1)
    private @Nullable BlockEntity siu$matchingMachine(@Nullable BlockEntity entity) {
        if (entity == null) return null;
        var block = BuiltInRegistries.BLOCK.getKey(entity.getBlockState().getBlock());
        if ("quarryplus".equals(block.getNamespace()) && !QuarryUpdates.matches(block.getPath(), tag)) return null;
        return entity;
    }
}
