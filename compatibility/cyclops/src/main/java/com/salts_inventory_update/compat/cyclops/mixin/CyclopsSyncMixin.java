package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.cyclops.CyclopsMenus;
import com.salts_inventory_update.compat.cyclops.CyclopsUpdates;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.network.PacketBase;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.cyclops.cyclopscore.inventory.container.ContainerExtended", remap = false)
abstract class CyclopsSyncMixin implements CyclopsUpdates.Listener {
    @Shadow @Final protected Player player;
    @Shadow protected abstract void initializeValues();
    @Unique private CyclopsUpdates.Viewer siu$viewer;

    @Override public CyclopsUpdates.Viewer siu$viewer() { return siu$viewer; }

    @Inject(method = "broadcastChanges", at = @At("HEAD"))
    private void siu$bindValues(CallbackInfo ci) {
        if (siu$viewer != null) return;
        var menu = (ContainerExtended) (Object) this;
        if (!(this.player instanceof ServerPlayer player)
                || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !CyclopsMenus.registered(menu.getType())) return;
        siu$viewer = new CyclopsUpdates.Viewer(player, DesktopSessions.activeNetworkSessionId(player), menu.getType());
        for (int key : menu.getValueIds())
            siu$sync(player, new ValueNotifyPacket(menu.getType(), key, menu.getValue(key)));
        // In vanilla this is driven by addSlotListener. Desktop sessions install
        // a synchronizer instead and have no per-player vanilla slot listener.
        initializeValues();
    }

    @WrapOperation(method = "setValue", at = {
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/PacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V"),
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/IPacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V")
    }, require = 1, allow = 1)
    private void siu$sendValue(@Coerce Object handler, PacketBase<?> packet, ServerPlayer player, Operation<Void> send) {
        if (siu$viewer == null || !(packet instanceof ValueNotifyPacket update)) {
            send.call(handler, packet, player);
            return;
        }
        siu$sync(player, update);
    }

    @Unique private void siu$sync(ServerPlayer player, ValueNotifyPacket update) {
        DesktopSessions.sendSessionPayload(player, siu$viewer.session(), ValueNotifyPacket.TYPE.id(),
                DesktopPayloadCodecs.encode(player.registryAccess(), ValueNotifyPacket.CODEC, update));
    }
}
