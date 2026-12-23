package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.implementations.UpgradeableScreen;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The assembler draws aura tooltips after super.extractRenderState(). The desktop has already drawn the base. */
@Pseudo
@Mixin(targets = "com.traverse.appliedthaumaturge.client.ArcaneAssemblerScreen", remap = false)
public abstract class ArcaneAssemblerTooltipMixin {
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lappeng/client/gui/implementations/UpgradeableScreen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"),
            remap = false)
    private boolean siu$drawBase(UpgradeableScreen<?> parent, GuiGraphicsExtractor graphics, int x, int y, float delta) {
        return !parent.isDesktopHosted();
    }
}
