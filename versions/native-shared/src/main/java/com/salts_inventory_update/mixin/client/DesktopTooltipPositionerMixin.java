package com.salts_inventory_update.mixin.client;

import com.salts_inventory_update.client.DesktopContainerClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DefaultTooltipPositioner.class)
abstract class DesktopTooltipPositionerMixin {
    // Vanilla measures content without the four-pixel background edge. Hotbar
    // hints can fit exactly against the right edge and lose their frame.
    @Inject(method = "positionTooltip(IILorg/joml/Vector2i;II)V", at = @At("TAIL"))
    private void salts_inventory_update$keepFrameVisible(int width, int height, Vector2i position,
            int contentWidth, int contentHeight, CallbackInfo callback) {
        if (!DesktopContainerClient.isDesktopVisible(Minecraft.getInstance())) return;
        // Leave an oversized axis alone for wrapping and scrolling providers.
        if (contentWidth <= width - 8) position.x = Math.max(4, Math.min(position.x, width - contentWidth - 4));
        if (contentHeight <= height - 8) position.y = Math.max(4, Math.min(position.y, height - contentHeight - 4));
    }
}
