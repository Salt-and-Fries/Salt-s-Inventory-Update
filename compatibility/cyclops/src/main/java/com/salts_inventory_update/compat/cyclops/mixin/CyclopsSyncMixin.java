package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.cyclops.CyclopsHost;
import net.minecraft.server.level.ServerPlayer;
import org.cyclops.cyclopscore.network.PacketBase;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "org.cyclops.cyclopscore.inventory.container.ContainerExtended", remap = false)
abstract class CyclopsSyncMixin implements CyclopsHost {
    @Shadow protected abstract void initializeValues();
    @Unique private int siu$cyclopsSession = -1;

    @Override public void siu$bindValues(int sessionId) {
        siu$cyclopsSession = sessionId;
        // In vanilla this is driven by addSlotListener. Desktop sessions install
        // a synchronizer instead and have no per-player vanilla slot listener.
        initializeValues();
    }

    @Override public void siu$releaseValues() {
        siu$cyclopsSession = -1;
    }

    @WrapOperation(method = "setValue", at = {
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/PacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V"),
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/IPacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V")
    }, require = 1, allow = 1)
    private void siu$sendValue(@Coerce Object handler, PacketBase<?> packet, ServerPlayer player, Operation<Void> send) {
        if (siu$cyclopsSession < 0 || !(packet instanceof ValueNotifyPacket update)) {
            send.call(handler, packet, player);
            return;
        }
        DesktopSessions.sendSessionPayload(player, siu$cyclopsSession, ValueNotifyPacket.TYPE.id(),
                DesktopPayloadCodecs.encode(player.registryAccess(), ValueNotifyPacket.CODEC, update));
    }
}
