package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyStationSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.ofek2608.crafting_on_a_stick.network.SBOpenCurios", remap = false)
abstract class LegacyCurioStationMixin {
    @WrapOperation(method = "lambda$handle$0", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;use("
                    + "Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;"
                    + "Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_41682_("
                    + "Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;"
                    + "Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;")
    }, require = 1)
    private static InteractionResultHolder<ItemStack> salts$equipped(ItemStack stack, Level level,
            Player player, InteractionHand hand, Operation<InteractionResultHolder<ItemStack>> original) {
        return LegacyStationSource.use(stack, () -> original.call(stack, level, player, hand));
    }
}
