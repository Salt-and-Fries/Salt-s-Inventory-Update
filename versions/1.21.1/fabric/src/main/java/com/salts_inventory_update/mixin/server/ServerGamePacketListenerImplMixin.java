package com.salts_inventory_update.mixin.server;

import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.salts_inventory_update.server.DesktopContainerSessions;
import com.salts_inventory_update.internal.desktop.MouseHand;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    @Redirect(method = "handleUseItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerPlayerGameMode;useItem(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private net.minecraft.world.InteractionResult salts_inventory_update$scopedCursorItem(
            net.minecraft.server.level.ServerPlayerGameMode mode, ServerPlayer player, net.minecraft.world.level.Level level,
            net.minecraft.world.item.ItemStack stack, net.minecraft.world.InteractionHand hand) {
        return MouseHand.use(player, hand, () -> mode.useItem(player, level, stack, hand));
    }

    @Redirect(method = "handleInteract", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/protocol/game/ServerboundInteractPacket;dispatch(Lnet/minecraft/network/protocol/game/ServerboundInteractPacket$Handler;)V"))
    private void salts_inventory_update$scopedEntityTarget(ServerboundInteractPacket packet, ServerboundInteractPacket.Handler handler) {
        DesktopContainerSessions.dispatchEntityInteraction(player, packet, handler);
    }

    @Redirect(method = "handleUseItemOn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerPlayerGameMode;useItemOn(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
    private net.minecraft.world.InteractionResult salts_inventory_update$scopedBlockTarget(
        net.minecraft.server.level.ServerPlayerGameMode mode, ServerPlayer player, net.minecraft.world.level.Level level,
        net.minecraft.world.item.ItemStack stack, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        return DesktopContainerSessions.withUseTarget(player, hit, stack.getItem(), () -> mode.useItemOn(player, level, stack, hand, hit));
    }
}
