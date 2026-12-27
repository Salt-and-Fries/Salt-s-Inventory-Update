package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** In 0.7.0+beta4 both WoodSet item factories supply the plain boat entity type. */
@Pseudo
@Mixin(targets = "net.regions_unexplored.item.type.RUBoatItem", remap = false)
abstract class RegionsBoatMixin {
    // The first get resolves the deferred supplier. The second selects the
    // entity before the publisher creates it, applies stack data and places it.
    @ModifyExpressionValue(method = "getBoat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/HitResult;"
        + "Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)"
        + "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;", remap = false, require = 1, allow = 1,
        at = @At(value = "INVOKE", target = "Ljava/util/function/Supplier;get()Ljava/lang/Object;", ordinal = 1))
    private Object siu$chestType(Object selected, Level level, HitResult hit, ItemStack stack) {
        if (!(selected instanceof EntityType<?> type) || stack.getItem() != (Object) this) return selected;
        var item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        var actual = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (!item.getNamespace().equals("regions_unexplored") || !item.getPath().endsWith("_chest_boat")
                || !item.getNamespace().equals(actual.getNamespace())
                || !actual.getPath().equals(item.getPath().replace("_chest_boat", "_boat"))
                || !BuiltInRegistries.ENTITY_TYPE.containsKey(item)) return selected;
        return BuiltInRegistries.ENTITY_TYPE.getValue(item);
    }
}
