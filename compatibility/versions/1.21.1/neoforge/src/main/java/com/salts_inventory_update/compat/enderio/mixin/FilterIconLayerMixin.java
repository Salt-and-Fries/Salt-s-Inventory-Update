package com.salts_inventory_update.compat.enderio.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.enderio.core.client.gui.widgets.BaseEnumPickerWidget", remap = false)
abstract class FilterIconLayerMixin {
    // EnderButton paints its button first. The partly transparent edge of the
    // damage dial must not punch through that button on the second composite.
    @WrapOperation(method = "renderButtonFace", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"),
            require = 1, allow = 1)
    private void siu$damageMode(GuiGraphics graphics, ResourceLocation sprite,
                                int x, int y, int w, int h, Operation<Void> draw) {
        boolean damage = sprite.getNamespace().equals("enderio") && sprite.getPath().startsWith("icon/damage_filter_mode/");
        LegacyFluidLayer.blended(damage, draw, graphics, sprite, x, y, w, h);
    }
}
