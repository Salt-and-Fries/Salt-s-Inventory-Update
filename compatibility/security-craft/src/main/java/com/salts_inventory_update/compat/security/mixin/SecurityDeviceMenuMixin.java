package com.salts_inventory_update.compat.security.mixin;

import com.salts_inventory_update.compat.nativewindows.SecurityDeviceAccess;
import net.geforcemods.securitycraft.inventory.CustomizeBlockMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep the publisher's distance and block checks. Recheck access on the
 * server before the menu can be used after a change to the device. */
@Pseudo
@Mixin(targets = {
        "net.geforcemods.securitycraft.inventory.AbstractKeypadFurnaceMenu",
        "net.geforcemods.securitycraft.inventory.BlockChangeDetectorMenu",
        "net.geforcemods.securitycraft.inventory.BlockPocketManagerMenu",
        "net.geforcemods.securitycraft.inventory.CustomizeBlockMenu",
        "net.geforcemods.securitycraft.inventory.InventoryScannerMenu",
        "net.geforcemods.securitycraft.inventory.KeycardReaderMenu",
        "net.geforcemods.securitycraft.inventory.LaserBlockMenu",
        "net.geforcemods.securitycraft.inventory.ProjectorMenu",
        "net.geforcemods.securitycraft.inventory.SecureTradingStationMenu",
        "net.geforcemods.securitycraft.inventory.SingleLensMenu",
        "net.geforcemods.securitycraft.inventory.TrophySystemMenu"
}, remap = false)
abstract class SecurityDeviceMenuMixin {
    @Inject(method = {"stillValid", "m_6875_"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$validateDevice(Player player, CallbackInfoReturnable<Boolean> result) {
        var menu = (AbstractContainerMenu) (Object) this;
        if (menu instanceof CustomizeBlockMenu modules && modules.entityId != -1) {
            result.setReturnValue(SecurityDeviceAccess.validEntity(player, modules));
        } else if (player instanceof ServerPlayer server && !SecurityDeviceAccess.validBlock(server, menu)) {
            result.setReturnValue(false);
        }
    }
}
