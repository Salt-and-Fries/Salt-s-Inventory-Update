package com.salts_inventory_update.compat.create.mixin;

import com.salts_inventory_update.compat.create.FlyPartial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Keep Fly's invalidation and disposal paths in charge of the texture. */
@Pseudo
@Mixin(targets = "com.zurrtum.create.client.catnip.gui.render.PartialElementRenderer", remap = false)
abstract class FlyPartialRendererMixin {
    @ModifyArg(method = "prepare", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"), index = 0)
    private Object siu$lookup(Object key) { return ((FlyPartial) key).siu$textureOwner(); }

    @ModifyArg(method = "prepare", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"), index = 0)
    private Object siu$store(Object key) { return ((FlyPartial) key).siu$textureOwner(); }
}
