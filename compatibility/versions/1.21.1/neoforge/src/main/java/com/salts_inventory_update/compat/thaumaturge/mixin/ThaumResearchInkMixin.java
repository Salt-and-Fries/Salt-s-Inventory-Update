package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.screen.research.ResearchTableScreen", remap = false)
abstract class ThaumResearchInkMixin {
    // Font and item flushes reset the blend factors in the middle of the palette.
    // The dragged symbol is drawn separately and can extend beyond the opaque table.
    @WrapMethod(method = {"drawPalette", "drawCombineTray", "drawSheet"}, remap = false, require = 3)
    private void siu$keepWood(GuiGraphics graphics, int x, int y, Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, graphics, x, y);
    }
}
