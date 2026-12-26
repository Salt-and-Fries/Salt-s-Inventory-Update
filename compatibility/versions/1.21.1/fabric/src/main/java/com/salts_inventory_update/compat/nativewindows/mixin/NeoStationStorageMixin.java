package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.nativewindows.PortableStationSources;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Preserve the native storage policy, but never write the grid into a different copy of the stick. */
@Pseudo
@Mixin(targets = "com.ofekn.crafting_on_a_stick.ModItems", remap = false)
public abstract class NeoStationStorageMixin {
    @ModifyArg(method = "damageAnvil", index = 2, remap = false, at = @At(value = "INVOKE",
            target = "Lcom/ofekn/crafting_on_a_stick/ModItems;searchInventory(Lnet/minecraft/world/entity/player/Player;"
                    + "Lnet/neoforged/neoforge/registries/DeferredItem;Ljava/util/function/Predicate;)Ljava/util/Optional;"))
    private static Predicate<ItemStack> salts$wearSource(Predicate<ItemStack> filter, @Local(argsOnly = true) Player player) {
        return PortableStationSources.wearFilter(player, filter);
    }

    @ModifyArg(method = "onContainerClosed", index = 2, remap = false, at = @At(value = "INVOKE",
            target = "Lcom/ofekn/crafting_on_a_stick/ModItems;searchInventory(Lnet/minecraft/world/entity/player/Player;"
                    + "Lnet/neoforged/neoforge/registries/DeferredItem;Ljava/util/function/Predicate;)Ljava/util/Optional;"))
    private static Predicate<ItemStack> salts$originalStation(Predicate<ItemStack> filter,
            @Local(argsOnly = true) AbstractContainerMenu menu) {
        return DesktopMenuBindings.itemSourceFilter(menu, filter);
    }
}
