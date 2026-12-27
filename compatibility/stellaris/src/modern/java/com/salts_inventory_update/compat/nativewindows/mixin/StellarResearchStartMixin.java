package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import org.exodusstudio.stellaris.client.screens.components.TexturedButton;
import org.exodusstudio.stellaris.client.screens.laboratory.ResearchScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.exodusstudio.stellaris.client.screens.laboratory.ResearchScreen", remap = false)
abstract class StellarResearchStartMixin {
    @Shadow(remap = false) private TexturedButton startResearchButton;

    // Stellaris refreshes active from the input and timer on every draw.
    // Starting a second trial would replace an uncollected SD card.
    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void siu$protectResearchOutput(CallbackInfo ci) {
        var menu = ((ResearchScreen) (Object) this).getMenu();
        if (startResearchButton.active && menu.getSlot(1).hasItem()
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu)
            startResearchButton.active = false;
    }
}
