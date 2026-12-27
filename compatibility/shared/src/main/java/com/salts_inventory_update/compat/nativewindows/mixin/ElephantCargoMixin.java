package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ElephantCargo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A bare SimpleContainer stays valid after its contents have dropped on death. */
@Pseudo
@Mixin(targets = "com.tristankechlo.livingthings.entity.ElephantEntity", remap = false)
abstract class ElephantCargoMixin implements ElephantCargo {
    @Shadow protected SimpleContainer entityInventory;
    @Shadow public abstract boolean hasChest();

    @Override
    public SimpleContainer siu$cargo() {
        return hasChest() ? entityInventory : null;
    }

    @Inject(method = "openInventory", at = @At("HEAD"), cancellable = true)
    private void siu$openCargo(Player player, CallbackInfo callback) {
        if (player instanceof ServerPlayer && hasChest()) {
            player.openMenu(this);
            callback.cancel();
        }
    }
}
