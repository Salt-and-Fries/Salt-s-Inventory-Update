package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.MysticalMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cucumber checks distance only. A detached machine must also stop serving
 * its inventory when a player destroys or replaces the block. */
@Pseudo
@Mixin(targets = "com.blakebr0.cucumber.container.BaseContainerMenu", remap = false)
abstract class MysticalMachineMixin implements MysticalMenus.Machine {
    @Unique private BlockEntity siu$machine;
    @Shadow public abstract BlockPos getBlockPos();

    @Override public BlockPos siu$machinePosition() { return getBlockPos(); }
    @Override public void siu$bindMachine(BlockEntity source) { siu$machine = source; }

    @Inject(method = {"stillValid", "m_6875_"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$validateMachine(Player player, CallbackInfoReturnable<Boolean> result) {
        if (siu$machine != null && (siu$machine.isRemoved() || siu$machine.getLevel() != player.level()
                || player.level().getBlockEntity(getBlockPos()) != siu$machine)) result.setReturnValue(false);
    }
}
