package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.KitchenSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "net.blay09.mods.cookingforblockheads.item.ItemRecipeBook", remap = false)
abstract class KitchenProviderMixin {
    @WrapMethod(method = {"use", "method_7836", "m_7203_"}, remap = false, require = 1)
    private InteractionResultHolder<ItemStack> siu$opening(Level level, Player player, InteractionHand hand,
                                                           Operation<InteractionResultHolder<ItemStack>> original) {
        if (!(player instanceof ServerPlayer)) return original.call(level, player, hand);
        return KitchenSessions.opening(player, player.getItemInHand(hand), () -> original.call(level, player, hand));
    }
}
