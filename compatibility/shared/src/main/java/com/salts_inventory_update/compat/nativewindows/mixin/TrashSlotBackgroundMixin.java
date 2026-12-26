package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Balm dispatches this callback for all screens since 1.21.11. A hosted screen
 * may just have initialized TrashSlot, but only a container owns its native hint.
 * Preserve the pending hint for that owner. The detached tab draws its own hints. */
@Pseudo
@Mixin(targets = "net.blay09.mods.trashslot.client.TrashSlotGuiHandler", remap = false)
abstract class TrashSlotBackgroundMixin {
    @Inject(method = "onBackgroundDrawn", at = @At("HEAD"), cancellable = true, require = 1)
    private static void siu$containerBackground(Screen screen, @Coerce Object graphics,
            int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!(screen instanceof AbstractContainerScreen<?>)) ci.cancel();
    }
}
