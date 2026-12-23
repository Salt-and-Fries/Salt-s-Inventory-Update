package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.StationWindows;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep upstream processing of side changes, search results, page versions and summaries. */
@Pseudo
@Mixin(targets = "com.breakinblocks.justenoughcraftingtables.net.ModNetwork", remap = false)
abstract class StationRepliesMixin {
    @Inject(method = "menu", at = @At("RETURN"), cancellable = true, remap = false)
    private static void salts$stationReply(Player player, int id, CallbackInfoReturnable<Object> reply) {
        if (!(player instanceof LocalPlayer) || reply.getReturnValue() != null) return;
        var menu = StationWindows.lookup(id);
        if (menu != null) reply.setReturnValue(menu);
    }
}
