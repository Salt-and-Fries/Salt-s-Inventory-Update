package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ArsJar;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.common.container.spirit.SpiritContainer", remap = false)
abstract class ArsJarValidityMixin {
    // Breaking a jar doesn't kill its cached entity. Distance and isAlive alone
    // would therefore keep a detached spirit inventory open after removal.
    @Inject(method = {"stillValid", "m_6875_"}, at = @At("RETURN"), cancellable = true, require = 1)
    private void siu$validJar(Player player, CallbackInfoReturnable<Boolean> callback) {
        if (callback.getReturnValueZ() && player instanceof ServerPlayer server
                && !ArsJar.valid(server, (AbstractContainerMenu) (Object) this)) callback.setReturnValue(false);
    }
}
