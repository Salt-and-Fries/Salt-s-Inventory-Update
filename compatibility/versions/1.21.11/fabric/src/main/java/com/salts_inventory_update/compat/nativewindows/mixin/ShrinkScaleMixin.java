package com.salts_inventory_update.compat.nativewindows.mixin;

import net.gigabit101.shrink.network.packets.PacketShrinkUpdate;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shrink 2.0.1.54 registers the scale packet but stops after updating its local preview. */
@Pseudo
@Mixin(targets = "net.gigabit101.shrink.client.ShrinkScreen", remap = false)
abstract class ShrinkScaleMixin {
    @Shadow private double SCALE;

    @Inject(method = "onButtonPress(Z)V", at = @At("RETURN"))
    private void siu$syncScale(boolean increase, CallbackInfo callback) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu.getClass().getName().equals("net.gigabit101.shrink.ShrinkingDeviceContainer"))
            player.connection.send(new ServerboundCustomPayloadPacket(new PacketShrinkUpdate(SCALE)));
    }
}
