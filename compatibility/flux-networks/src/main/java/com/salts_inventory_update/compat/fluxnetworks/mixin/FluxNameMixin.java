package com.salts_inventory_update.compat.fluxnetworks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The device-name hint is drawn separately from the edit box and misses its clip. */
@Pseudo
@Mixin(targets = "sonar.fluxnetworks.client.gui.GuiFluxDeviceHome", remap = false)
abstract class FluxNameMixin {
    @WrapOperation(method = "drawForegroundLayer", require = 1, allow = 1, at = {
            @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I"),
            @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/GuiGraphics;m_280488_(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I")
    })
    private int siu$fitHint(GuiGraphics graphics, Font font, String text, int x, int y, int color, Operation<Integer> draw) {
        if (DesktopClientApi.isDesktopAvailable()) {
            Screen screen = (Screen) (Object) this;
            for (var child : screen.children()) {
                if (!(child instanceof EditBox box) || box.getX() + 4 != x
                        || box.getY() + (box.getHeight() - 8) / 2 != y || !box.getValue().isEmpty()) continue;
                int width = Math.max(0, box.getWidth() - 8);
                if (font.width(text) > width) {
                    if (box.isHovered()) {
                        screen.setTooltipForNextRenderPass(List.of(Component.literal(text).getVisualOrderText()));
                    }
                    String dots = font.plainSubstrByWidth("...", width);
                    text = font.plainSubstrByWidth(text, width - font.width(dots)) + dots;
                }
                break;
            }
        }
        return draw.call(graphics, font, text, x, y, color);
    }
}
