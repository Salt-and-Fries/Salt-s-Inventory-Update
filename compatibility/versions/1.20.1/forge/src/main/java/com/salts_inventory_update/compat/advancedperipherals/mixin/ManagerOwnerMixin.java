package com.salts_inventory_update.compat.advancedperipherals.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = ManagerSyncPlugin.MANAGER, remap = false)
abstract class ManagerOwnerMixin {
    @Shadow private UUID owner;

    // AP consumes the binding on insertion. Its resulting slot stack no longer carries the UUID.
    @WrapMethod(method = {"setItem", "m_6836_"}, remap = false, require = 1)
    private void siu$syncOwner(int index, ItemStack card, Operation<Void> original) {
        UUID previous = owner;
        original.call(index, card);
        var entity = (BlockEntity) (Object) this;
        if (!Objects.equals(previous, owner) && entity.getLevel() instanceof ServerLevel level && !entity.isRemoved()) {
            var state = entity.getBlockState();
            level.sendBlockUpdated(entity.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Inject(method = {"load", "m_142466_"}, at = @At("HEAD"), remap = false)
    private void siu$clearOwnerDisplay(CompoundTag tag, CallbackInfo ci) {
        var level = ((BlockEntity) (Object) this).getLevel();
        if (level != null && level.isClientSide && tag.getBoolean(ManagerSyncPlugin.CLEARED)) owner = null;
    }
}
