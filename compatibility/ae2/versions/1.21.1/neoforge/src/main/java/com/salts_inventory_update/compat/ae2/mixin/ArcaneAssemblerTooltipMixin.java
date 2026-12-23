package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.implementations.UpgradeableScreen;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The assembler draws aura tooltips after super.render(). The desktop has already drawn the base. */
@Pseudo
@Mixin(targets = "com.traverse.appliedthaumaturge.client.ArcaneAssemblerScreen", remap = false)
public abstract class ArcaneAssemblerTooltipMixin {
    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target =
            "Lappeng/client/gui/implementations/UpgradeableScreen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"),
            remap = false)
    private boolean siu$drawBase(UpgradeableScreen<?> parent, GuiGraphics graphics, int x, int y, float delta) {
        return !parent.isDesktopHosted();
    }
}
