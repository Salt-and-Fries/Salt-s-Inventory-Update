package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Marks the affected client event for the guarded predicate repair in NativeWindowsMixinPlugin. */
@Pseudo
@Mixin(targets = "dev.latvian.mods.betteradvancedtooltips.BATClientEventHandler", remap = false)
abstract class BatPatchGuardMixin {}
