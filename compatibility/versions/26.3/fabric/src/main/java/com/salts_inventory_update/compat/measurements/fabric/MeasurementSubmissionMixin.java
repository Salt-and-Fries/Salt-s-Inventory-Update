package com.salts_inventory_update.compat.measurements.fabric;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Collect the original measurement nodes before the GPU render pass begins. */
@Pseudo
@Mixin(targets = "com.mrbysco.measurements.ClientMeasurementsFabric", remap = false)
abstract class MeasurementSubmissionMixin {
    @WrapOperation(method = "onInitializeClient", at = @At(value = "INVOKE",
            target = "Lnet/fabricmc/fabric/api/event/Event;register(Ljava/lang/Object;)V"), require = 0)
    private void siu$collectMeasurements(Event<?> event, Object callback, Operation<Void> register) {
        // 6.0.0 measures text after translucent terrain. A new digit can require a glyph upload,
        // which RenderPearl forbids inside that pass. Both events supply the same LevelRenderContext.
        if (event == LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN
                && callback instanceof LevelRenderEvents.AfterTranslucentTerrain measurement
                && FabricLoader.getInstance().getModContainer("measurements")
                        .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("6.0.0")).orElse(false)) {
            register.call(LevelRenderEvents.COLLECT_SUBMITS,
                    (LevelRenderEvents.CollectSubmits) measurement::afterTranslucentTerrain);
        } else {
            register.call(event, callback);
        }
    }
}
