package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.compat.nativewindows.PortableStationSources;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Forge checks the two hands, then equipped slots. Only let the opening stack pay for a desktop take. */
@Pseudo
@Mixin(targets = "com.ofek2608.crafting_on_a_stick.ModItems", remap = false)
public abstract class LegacyStationWearMixin {
    @ModifyArg(method = "damageAnvil", index = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lcom/ofek2608/crafting_on_a_stick/ModItems;damageAnvilItemStack(Lnet/minecraft/world/item/ItemStack;)"
                    + "Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack salts$wearSource(ItemStack candidate, @Local(argsOnly = true) Player player) {
        return PortableStationSources.wearFilter(player, stack -> true).test(candidate) ? candidate : ItemStack.EMPTY;
    }
}
