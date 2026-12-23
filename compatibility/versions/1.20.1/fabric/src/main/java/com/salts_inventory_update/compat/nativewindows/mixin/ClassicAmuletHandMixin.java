package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.nativewindows.ClassicHeartSource;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The amulet serializer exits early if it is no longer held. Hosted menus
 * already have their target stack, so keep their save path reachable. */
@Pseudo
@Mixin(targets = {
    "com.traverse.bhc.common.container.HeartAmuletContainer",
    "com.traverse.bhc.common.container.SoulHeartAmuletContainer"
}, remap = false)
abstract class ClassicAmuletHandMixin {
    @ModifyExpressionValue(method = {"removed", "m_6877_"}, require = 1, remap = false, at = {
        @At(value = "INVOKE", target = "Lcom/traverse/bhc/common/items/ItemHeartAmulet;getHandForAmulet(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/InteractionHand;"),
        @At(value = "INVOKE", target = "Lcom/traverse/bhc/common/items/ItemSoulHeartAmulet;getHandForAmulet(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/InteractionHand;")
    })
    private InteractionHand siu$preserveSave(InteractionHand hand) {
        return hand == null && ((ClassicHeartSource) this).siu$isHeartContainerHosted()
            ? InteractionHand.MAIN_HAND : hand;
    }
}
