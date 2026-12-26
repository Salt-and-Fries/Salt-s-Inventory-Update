package com.salts_inventory_update.compat.dimstorage.mixin;

import com.salts_inventory_update.compat.nativewindows.DimPermissions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Older chests defer to an always-valid storage inventory. Tanks use the
 * base menu's unconditional result. Tablets are intentionally portable. */
@Pseudo
@Mixin(targets = {
        "edivad.dimstorage.container.ContainerDimChest",
        "edivad.dimstorage.container.ContainerDimTank",
        "edivad.dimstorage.menu.DimChestMenu",
        "edivad.dimstorage.menu.DimStorageMenu"
}, remap = false)
abstract class DimMenuMixin {
    @Inject(method = {"stillValid", "m_6875_"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$checkDevice(Player player, CallbackInfoReturnable<Boolean> result) {
        if (player instanceof ServerPlayer server && !DimPermissions.attached(server, (AbstractContainerMenu) (Object) this))
            result.setReturnValue(false);
    }
}
