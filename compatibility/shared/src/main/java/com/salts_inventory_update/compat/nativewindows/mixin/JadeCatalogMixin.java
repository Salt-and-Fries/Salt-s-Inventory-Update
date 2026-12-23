package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.CreativeTooltipLines;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Only Jade's NeoForge gather callback has this descriptor. Other loaders and releases
 * can ship the same ClientProxy class without the callback. */
@Pseudo
@Mixin(targets = "snownee.jade.util.ClientProxy", remap = false)
abstract class JadeCatalogMixin {
    @WrapOperation(method = "onTooltip(Lnet/neoforged/neoforge/client/event/RenderTooltipEvent$GatherComponents;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", remap = false),
        remap = false, require = 0)
    private static boolean salts$catalogName(List<Object> lines, Object name, Operation<Boolean> original) {
        return CreativeTooltipLines.insertJadeName(lines, name) || original.call(lines, name);
    }
}
