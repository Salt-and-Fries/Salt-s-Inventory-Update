package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.compat.mekanism.QioDashboard;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {"mekanism.common.inventory.container.tile.QIODashboardContainer",
        "mekanism.common.inventory.container.item.PortableQIODashboardContainer"}, remap = false)
abstract class QioMenuMixin implements QioDashboard.Subscription {
    @Unique private QioDashboard.Viewer siu$viewer;

    @Override public void siu$bind(QioDashboard.Viewer viewer) {
        siu$viewer = viewer;
    }

    // Invalidate the entire detached menu, including regular slots and shift-clicks,
    // if a second user switches its frequency or withdraws access.
    @Inject(method = {"stillValid", "m_6875_"}, at = @At("RETURN"), cancellable = true)
    private void siu$checkViewer(Player player, CallbackInfoReturnable<Boolean> result) {
        if (siu$viewer != null && result.getReturnValueZ() && (player != siu$viewer.player() || !siu$viewer.valid())) {
            result.setReturnValue(false);
        }
    }
}
