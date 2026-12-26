package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Runs the plugin's optional renderer correction after Accessories' own mixin. */
@Pseudo
@Mixin(targets = "io.wispforest.accessories.client.MPOATVConstructingVertexConsumer", priority = 500, remap = false)
abstract class AccessoriesVertexConsumerMixin {}
