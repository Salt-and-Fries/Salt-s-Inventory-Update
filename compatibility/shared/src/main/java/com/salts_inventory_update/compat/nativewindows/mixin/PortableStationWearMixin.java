package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.compat.nativewindows.PortableStationSources;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The 26.x anvil tests each wear tier through the two-argument inventory lookup. */
@Pseudo
@Mixin(targets = "com.ofekn.crafting_on_a_stick.CoasUtils", remap = false)
public abstract class PortableStationWearMixin {
    @ModifyArg(method = "searchInventory(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/Item;)Ljava/util/Optional;",
            index = 2, remap = false, at = @At(value = "INVOKE",
            target = "Lcom/ofekn/crafting_on_a_stick/CoasUtils;searchInventory(Lnet/minecraft/world/entity/player/Player;"
                    + "Lnet/minecraft/world/item/Item;Ljava/util/function/Predicate;)Ljava/util/Optional;"))
    private static Predicate<ItemStack> salts$wearSource(Predicate<ItemStack> filter, @Local(argsOnly = true) Player player) {
        return PortableStationSources.wearFilter(player, filter);
    }
}
