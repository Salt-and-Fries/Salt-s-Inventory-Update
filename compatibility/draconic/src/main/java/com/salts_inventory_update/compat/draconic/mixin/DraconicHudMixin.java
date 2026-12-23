package com.salts_inventory_update.compat.draconic.mixin;

import codechicken.lib.gui.modular.ModularGui;
import com.brandon3055.draconicevolution.client.gui.modular.ModularItemGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The two published module panels switch straight to the non-menu HUD
 * editor. Release only their own live container while it is still current. */
@Pseudo
@Mixin(targets = "com.brandon3055.draconicevolution.client.gui.modular.ModularItemGui", remap = false)
abstract class DraconicHudMixin {
    @Inject(method = "lambda$buildGui$4", at = @At("HEAD"))
    private static void siu$finishModules(ModularGui gui, CallbackInfo callback) {
        var minecraft = gui.mc();
        if (gui.getScreen() instanceof ModularItemGui.Screen modules && minecraft.screen == modules
                && minecraft.player != null && minecraft.player.containerMenu == modules.getMenu()) {
            minecraft.player.closeContainer();
        }
    }
}
