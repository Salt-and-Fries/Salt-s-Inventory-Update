package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.LegacyStationSource;
import com.salts_inventory_update.compat.nativewindows.PortableStationSources;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.ofek2608.crafting_on_a_stick.ItemOnAStick", remap = false)
public abstract class LegacyPortableStationOpeningMixin {
    @WrapMethod(method = {"use", "m_7203_"}, remap = false)
    private InteractionResultHolder<ItemStack> salts$openStation(Level level, Player player, InteractionHand hand,
            Operation<InteractionResultHolder<ItemStack>> original) {
        ItemStack stack = LegacyStationSource.original(player.getItemInHand(hand));
        if (stack.getItem() != (Object) this) return original.call(level, player, hand);
        return PortableStationSources.open(player, stack, InteractionResultHolder.fail(stack),
                () -> original.call(level, player, hand));
    }
}
