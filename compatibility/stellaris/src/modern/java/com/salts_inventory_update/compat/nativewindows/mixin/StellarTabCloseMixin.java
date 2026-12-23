package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Several pages close the vanilla container immediately before requesting
 * the next one. A detached transition needs its original session until ACK. */
@Pseudo
@Mixin(targets = {
        "org.exodusstudio.stellaris.common.menus.laboratory.ResearchMenu",
        "org.exodusstudio.stellaris.common.menus.laboratory.VaccineMenu",
        "org.exodusstudio.stellaris.common.menus.engineering_station.RocketStationMenu"
}, remap = false)
abstract class StellarTabCloseMixin {
    @Redirect(method = {"openVaccineTab", "openResearchMenu", "openUpgradeScreen"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;closeContainer()V"))
    private void siu$transition(Player player) {
        var owner = (AbstractContainerMenu) (Object) this;
        if (!player.level().isClientSide() || DesktopClientApi.findHostedMenu(owner.containerId, owner.getType()) != owner)
            player.closeContainer();
    }
}
