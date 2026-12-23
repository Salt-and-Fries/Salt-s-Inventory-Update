package com.salts_inventory_update.compat.titanium.mixin;

import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.titanium.TransferLabelMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A different decal can replace the one underneath an open editor. Titanium's
 * button messages resolve the latest locator, but upgrade slots still belong
 * to the old provider. End the detached editor when those owners diverge. */
@Pseudo
@Mixin(targets = "com.hrznstudio.titanium.container.BasicAddonContainer", remap = false)
abstract class TransferLabelValidityMixin {
    @Inject(method = "stillValid", at = @At("RETURN"), cancellable = true, remap = false)
    private void siu$labelAttached(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || !(player instanceof ServerPlayer server)) return;
        var menu = (BasicAddonContainer) (Object) this;
        if (TransferLabelMenus.owns(menu) && DesktopSessions.hasOpenSessionMatching(server, active -> active == menu)
                && menu.getLocatorInstance().locale(player).orElse(null) != menu.getProvider())
            cir.setReturnValue(false);
    }
}
