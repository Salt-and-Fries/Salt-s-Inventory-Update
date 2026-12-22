package com.salts_inventory_update.compat.enderio.mixin;

import com.salts_inventory_update.compat.enderio.ConduitBinding;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.enderio.enderio.content.conduits.menu.ConduitMenu", remap = false)
abstract class ConduitMenuMixin {
    @Redirect(method = "broadcastChanges", require = 3, at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private void siu$sync(ServerPlayer player, CustomPacketPayload first, CustomPacketPayload... additional) {
        if (ConduitBinding.forward(player, (AbstractContainerMenu) (Object) this, first)) {
            for (var packet : additional) PacketDistributor.sendToPlayer(player, packet);
        } else PacketDistributor.sendToPlayer(player, first, additional);
    }
}
