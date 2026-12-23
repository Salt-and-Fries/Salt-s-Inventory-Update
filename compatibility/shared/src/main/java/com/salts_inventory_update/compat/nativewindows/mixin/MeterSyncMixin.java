package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.MeterWindow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Use the packet's window ID only for the exact hosted meter. The publisher
 * still checks the ID and decodes the original synchronized fields. */
@Pseudo
@Mixin(targets = "com.almostreliable.energymeter.network.packet.MenuSyncPacket", remap = false)
abstract class MeterSyncMixin {
    @Shadow @Final private int wid;

    @Redirect(method = "handle", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"))
    private static AbstractContainerMenu siu$receiver(Player player, @Coerce Object message, @Coerce Object context) {
        var menu = MeterWindow.hosted(((MeterSyncMixin) message).wid);
        return menu == null ? player.containerMenu : menu;
    }
}
