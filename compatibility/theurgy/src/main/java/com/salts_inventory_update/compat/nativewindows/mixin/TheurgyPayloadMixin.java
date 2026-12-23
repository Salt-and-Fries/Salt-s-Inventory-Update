package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Resolve only the message's own session without switching the player's global container. */
@Pseudo
@Mixin(targets = {
        "com.klikli_dev.theurgy.network.messages.MessageClearMenu",
        "com.klikli_dev.theurgy.network.messages.MessageSetListFilterScreenOption",
        "com.klikli_dev.codedefinedgui.internal.network.SetFilterGhostSlotMessage",
        "com.klikli_dev.codedefinedgui.internal.network.AddAttributeFilterRuleMessage"
}, remap = false)
abstract class TheurgyPayloadMixin {
    @Redirect(method = "onServerReceived", at = @At(value = "FIELD",
            target = "Lnet/minecraft/server/level/ServerPlayer;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"))
    private AbstractContainerMenu siu$filterSession(ServerPlayer player) {
        return DesktopSessions.activeNetworkMenu(player).orElse(player.containerMenu);
    }
}
