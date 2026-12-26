package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.PortableStationSources;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Both direct use and wheel actions pass the real inventory stack through this entry point. */
@Pseudo
@Mixin(targets = {"com.ofekn.crafting_on_a_stick.ItemOnAStick",
        "com.ofekn.crafting_on_a_stick.item.ItemOnAStick"}, remap = false)
public abstract class PortableStationOpeningMixin {
    @WrapMethod(method = "openContainer", remap = false)
    private ItemStack salts$openStation(Player player, ItemStack stack, Operation<ItemStack> original) {
        return PortableStationSources.open(player, stack, stack, () -> original.call(player, stack));
    }
}
