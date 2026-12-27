package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The first input renderer in 0.7.53 calls value() before its null check.
 * A moved window can open with no row under the pointer. Keep the new
 * item widget empty until XyCraft has actually selected a recipe. */
@Pseudo
@Mixin(targets = "tv.soaryn.xycraft.machines.gui.ProtoUI", remap = false)
abstract class XyProtoPreview {
    @ModifyExpressionValue(method = "lambda$init$3", require = 0, at = @At(value = "FIELD", ordinal = 0,
            target = "Ltv/soaryn/xycraft/machines/gui/ProtoUI$Context;Recipe:Lnet/minecraft/world/item/crafting/RecipeHolder;"))
    private RecipeHolder<?> siu$awaitSelection(RecipeHolder<?> recipe, @Cancellable CallbackInfo ci) {
        if (recipe == null && DesktopNativeRenderTarget.current().isPresent()) ci.cancel();
        return recipe;
    }
}
