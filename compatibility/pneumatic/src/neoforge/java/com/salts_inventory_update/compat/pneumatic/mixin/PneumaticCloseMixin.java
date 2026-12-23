package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.compat.pneumatic.PneumaticMenus;
import me.desht.pneumaticcraft.common.inventory.SecurityStationHackingMenu;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The loader event cannot distinguish an individual close from workspace teardown. */
@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.common.block.entity.utility.SecurityStationBlockEntity$Listener", remap = false)
abstract class PneumaticCloseMixin {
    @Inject(method = "onContainerClose", at = @At("HEAD"), cancellable = true)
    private static void siu$practiceReturn(PlayerContainerEvent.Close event, CallbackInfo ci) {
        if (event.getContainer() instanceof SecurityStationHackingMenu
                && event.getContainer() instanceof PneumaticMenus.Fields fields && fields.siu$desktopClosed())
            ci.cancel();
    }
}
