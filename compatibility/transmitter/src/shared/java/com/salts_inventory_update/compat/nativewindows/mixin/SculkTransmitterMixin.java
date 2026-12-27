package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.SculkAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.kyanite.deeperdarker.content.items.SculkTransmitterItem", remap = false)
abstract class SculkTransmitterMixin {
    @Inject(method = "transmit", at = @At("HEAD"), require = 1)
    private static void siu$before(CallbackInfoReturnable<InteractionResult> cir,
            @Local(argsOnly = true) Player player, @Share("opening") LocalRef<SculkAccess> opening) {
        if (player instanceof ServerPlayer server && !player.isCrouching() && DesktopSessions.shouldCapture(server))
            opening.set(new SculkAccess(server));
    }

    @Inject(method = "transmit", at = @At("RETURN"), require = 1)
    private static void siu$after(CallbackInfoReturnable<InteractionResult> cir,
            @Local(argsOnly = true) Player player, @Local(argsOnly = true) ItemStack stack,
            @Share("opening") LocalRef<SculkAccess> opening) {
        if (opening.get() != null && cir.getReturnValue().consumesAction())
            opening.get().bind((ServerPlayer) player, stack);
    }

    @Inject(method = "isLinked", at = @At("HEAD"), cancellable = true, require = 1)
    private static void siu$checkOwnLink(ItemStack candidate, CallbackInfoReturnable<Boolean> cir) {
        var active = SculkAccess.CHECKING.get();
        if (active != null && (active.isEmpty() || !ItemStack.matches(candidate, active))) cir.setReturnValue(false);
    }
}
