package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopHudView;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Almost Unified draws the indicator inside JEI's translated recipe pose.
 * Minecraft's tooltip positioner needs the pointer in screen coordinates. */
@Pseudo
@Mixin(targets = {"com.almostreliable.unified.compat.RecipeIndicator",
        "com.almostreliable.unified.compat.viewer.RecipeIndicator"}, remap = false)
abstract class UnifiedRecipeTooltipMixin {
    @WrapOperation(method = "renderTooltip", require = 1, allow = 1, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;m_280245_(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_51447(Lnet/minecraft/class_327;Ljava/util/List;II)V")
    })
    private static void siu$positionIndicator(GuiGraphics graphics, Font font, List<FormattedCharSequence> lines,
                                               int x, int y, Operation<Void> draw) {
        if (!(Minecraft.getInstance().screen instanceof DesktopHudView)) {
            draw.call(graphics, font, lines, x, y);
            return;
        }
        var pose = graphics.pose();
        pose.pushPose();
        try {
            var matrix = pose.last().pose();
            int screenX = Math.round(matrix.m30() + x);
            int screenY = Math.round(matrix.m31() + y);
            matrix.m30(0).m31(0);
            draw.call(graphics, font, lines, screenX, screenY);
        } finally {
            pose.popPose();
        }
    }

    // The publisher subtracts 200 plus the local pointer X before wrapping.
    // At higher GUI scales that can leave zero pixels for each line.
    @ModifyConstant(method = "lambda$renderTooltip$6", constant = @Constant(intValue = 200), require = 1, allow = 1)
    private static int siu$indicatorMargin(int original, Font font, Screen screen, double localX, Component line) {
        // Cancel the local offset, leaving eight pixels on either side of a full-width tooltip.
        return screen instanceof DesktopHudView ? 16 - (int) localX : original;
    }
}
