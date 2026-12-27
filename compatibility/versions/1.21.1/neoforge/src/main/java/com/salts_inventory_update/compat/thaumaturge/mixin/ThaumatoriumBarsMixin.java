package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The selected recipe paints translucent aspect gauges over a solid metal well. */
@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.screen.ThaumatoriumScreen", remap = false)
abstract class ThaumatoriumBarsMixin {
    @WrapMethod(method = "renderBackgroundOverlay", remap = false, require = 1)
    private void siu$preserveWell(GuiGraphics graphics, int x, int y, float delta, Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, graphics, x, y, delta);
    }
}
