package com.salts_inventory_update.compat.rftools.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge queues a block update when a missing attachment is first read.
 * RFTools normally first reads its shield data while writing the initial
 * update, re-entering ChunkHolder.broadcastChanges for the same section.
 * Read the publisher's default after the placed stack has supplied any
 * saved configuration, before that section is flushed. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsbuilder.modules.shield.blocks.ShieldProjectorBlock", remap = false)
abstract class ShieldPlacementMixin {
    @Inject(method = "setPlacedBy", at = @At("RETURN"), require = 1)
    private void siu$initializeShield(Level level, BlockPos pos, BlockState state, LivingEntity placer,
                                      ItemStack stack, CallbackInfo info) {
        if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof ShieldDataAccess projector)
            projector.siu$shieldColor();
    }
}
