package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** In 26.1.2 the addon moved resource, graph and estimate tooltips from
 * renderTooltip to the tail of extractRenderState. A hosted caller only needs
 * that tail. AEWindow has already drawn the body, controls and base tooltips. */
@Pseudo
@Mixin(targets = "com.ultramega.appliedflowanalytics.screen.FlowTerminalScreen", remap = false)
public abstract class FlowTooltipMixin {
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lappeng/client/gui/AEBaseScreen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"),
            remap = false)
    private boolean salts$flowBase(AEBaseScreen<?> parent, GuiGraphicsExtractor graphics, int x, int y, float delta) {
        return !parent.isDesktopHosted();
    }
}
