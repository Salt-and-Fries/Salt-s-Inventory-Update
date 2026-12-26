package com.salts_inventory_update.compat.mahou.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** A new scroll has no caster. Preserve that distinction when Forge copies the capability.
 * An invented empty name would make each copy differ and advance both menus every tick. */
@Pseudo
@Mixin(targets = "stepsword.mahoutsukai.capability.scrollmahou.ScrollMahouStorage", remap = false)
abstract class ScrollMahouStorageMixin {
    @Shadow private static String CASTER_NAME;

    @ModifyArg(method = "readNBT", index = 0, require = 1, allow = 1, at = @At(value = "INVOKE",
        target = "Lstepsword/mahoutsukai/capability/scrollmahou/IScrollMahou;setCasterName(Ljava/lang/String;)V"))
    private static String siu$preserveAbsentCaster(String name, @Local(argsOnly = true) Tag saved) {
        return saved instanceof CompoundTag data && !data.contains(CASTER_NAME) ? null : name;
    }
}
