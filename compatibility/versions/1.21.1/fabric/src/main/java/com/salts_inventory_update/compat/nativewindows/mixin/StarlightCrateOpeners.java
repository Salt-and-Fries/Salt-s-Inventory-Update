package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A periodic lid recount otherwise closes a crate while a detached window still owns it. */
@Pseudo
@Mixin(targets = "cn.leolezury.eternalstarlight.common.block.entity.CrateBlockEntity$1", remap = false)
public abstract class StarlightCrateOpeners {
    @Inject(method = {"isOwnContainer", "method_31679"}, at = @At("RETURN"), cancellable = true, remap = false)
    private void salts$crateOpen(Player player, CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValueZ() && DesktopSessions.hasOpenSessionMatching(player, menu ->
                menu.getClass().getName().equals("cn.leolezury.eternalstarlight.common.item.menu.CrateMenu")
                && menu.getSlot(0).container instanceof StarlightCrateAccess crate
                && crate.salts$crateCounter() == (Object) this)) result.setReturnValue(true);
    }
}
