package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.screen.golem.GolemBuilderScreen", remap = false)
abstract class ThaumGolemFrameMixin {
    // The five transparent icon frames share the same opaque metal backing.
    @WrapMethod(method = "renderLabels", remap = false, require = 1)
    private void siu$keepPanel(GuiGraphics graphics, int x, int y, Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, graphics, x, y);
    }
}
