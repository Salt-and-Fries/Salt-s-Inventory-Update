package com.salts_inventory_update.compat.create.mixin;

import com.salts_inventory_update.compat.create.FlyMenus;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.zurrtum.create.foundation.gui.menu.MenuProvider", remap = false)
interface FlyOpeningMixin {
    @Inject(method = {
            "openHandledScreen(Lnet/minecraft/server/level/ServerPlayer;Lcom/zurrtum/create/foundation/gui/menu/MenuProvider;)V",
            "openHandledScreen(Lnet/minecraft/class_3222;Lcom/zurrtum/create/foundation/gui/menu/MenuProvider;)V"
    }, at = @At("HEAD"), cancellable = true, require = 1)
    private static void siu$open(ServerPlayer player, @Coerce Object provider, CallbackInfo callback) {
        if (FlyMenus.open(player, provider)) callback.cancel();
    }
}
