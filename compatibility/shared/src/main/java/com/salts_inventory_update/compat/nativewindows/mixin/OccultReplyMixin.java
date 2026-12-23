package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.nativewindows.OccultStorageWindow;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Substitute only this reply's screen read. Never swap the client's current screen. */
@Pseudo
@Mixin(targets = {
    "com.klikli_dev.occultism.network.MessageUpdateStacks",
    "com.klikli_dev.occultism.network.MessageUpdateLinkedMachines",
    "com.klikli_dev.occultism.network.messages.MessageUpdateStacks",
    "com.klikli_dev.occultism.network.messages.MessageUpdateLinkedMachines"
}, remap = false)
abstract class OccultReplyMixin {
    @ModifyExpressionValue(method = "onClientReceived", remap = false, require = 1, at = {
        @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;"),
        @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_91080_:Lnet/minecraft/client/gui/screens/Screen;"),
        @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;screen()Lnet/minecraft/client/gui/screens/Screen;")
    })
    private Screen siu$addressed(Screen screen) { return OccultStorageWindow.replyTarget(screen); }
}
