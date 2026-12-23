package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Keep the station's authoritative recomputation. Let the owning menu synchronizer send its result. */
@Pseudo
@Mixin(targets = "com.breakinblocks.justenoughcraftingtables.menu.StationMenu", remap = false)
abstract class StationResultMixin {
    @Shadow @Final private Player player;

    @ModifyVariable(method = "updateResult", at = @At("HEAD"), argsOnly = true, index = 1, remap = false)
    private boolean salts$sendResultDirectly(boolean direct) {
        if (!direct || !(player instanceof ServerPlayer server)) return direct;
        // JECT's direct vanilla packet increments the menu state ID and marks slot 0 sent.
        // A desktop session never receives that packet, so its next operation would be stale.
        return DesktopSessions.activeNetworkMenu(server).orElse(null) != (Object) this
            && !DesktopSessions.hasOpenSessionMatching(server, menu -> menu == (Object) this);
    }
}
