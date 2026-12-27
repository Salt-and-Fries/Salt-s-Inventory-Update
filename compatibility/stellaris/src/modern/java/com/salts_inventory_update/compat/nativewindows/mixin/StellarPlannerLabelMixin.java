package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.exodusstudio.stellaris.client.screens.components.TexturedButton;
import org.exodusstudio.stellaris.client.screens.engineering_station.SpaceStationPlannerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.exodusstudio.stellaris.client.screens.engineering_station.SpaceStationPlannerScreen", remap = false)
abstract class StellarPlannerLabelMixin {
    @Shadow(remap = false) private TexturedButton buildButton;

    // checkStateChange only updates a planner that is the global Minecraft
    // screen. Read its real button, since resizing also rebuilds that widget.
    @Inject(method = "extractBackground", at = @At("HEAD"))
    private void siu$showPlannerAction(CallbackInfo ci) {
        var screen = (SpaceStationPlannerScreen) (Object) this;
        var menu = screen.getMenu();
        if (!(buildButton.text.getContents() instanceof TranslatableContents label)) return;
        String stale = menu.checked ? "stellaris.screen.space_station_planner.check"
                : "stellaris.screen.space_station_planner.build";
        if (stale.equals(label.getKey()) && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu)
            screen.onCheckChange(menu.checked);
    }
}
