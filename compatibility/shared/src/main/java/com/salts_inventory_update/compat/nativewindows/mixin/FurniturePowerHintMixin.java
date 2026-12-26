package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The world indicator normally sits behind the attached player inventory.
 * Keep the warning visible once when that grid moves away from an open appliance. */
@Pseudo
@Mixin(targets = "com.mrcrayfish.furniture.refurbished.client.gui.overlay.NodeIndicatorOverlay", remap = false)
abstract class FurniturePowerHintMixin {
    @Inject(method = "drawLabel", at = @At("HEAD"), cancellable = true)
    private void siu$worldPowerHint(Minecraft client, @Coerce Object graphics, Component label,
                                    int u, int v, CallbackInfo ci) {
        // Publisher checks for the wrench and powered networks precede this label.
        if (!(label.getContents() instanceof TranslatableContents text)
                || !text.getKey().equals("gui.refurbished_furniture.no_power")) return;
        var workspace = DesktopClientApi.currentWorkspace().orElse(null);
        if (workspace == null || !workspace.isNativeScreenActive()) return;
        for (var window : workspace.windows()) {
            if (window.handle().showsPointedBlockRegion("refurbished_furniture:no_power")) {
                ci.cancel();
                return;
            }
        }
    }
}
