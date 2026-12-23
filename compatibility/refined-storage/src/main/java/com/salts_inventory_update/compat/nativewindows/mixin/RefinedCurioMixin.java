package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.refined.RefinedSources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Both released record types already expose identifier() and index(). */
@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.curios.CuriosSlotReference",
        "com.refinedmods.refinedstorage.curios.CuriosPlayerSlotReference"}, remap = false)
abstract class RefinedCurioMixin implements RefinedSources.Equipped {}
