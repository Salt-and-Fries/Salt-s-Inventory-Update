package com.salts_inventory_update.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;

import com.salts_inventory_update.internal.desktop.DesktopResultSnapshots;
import com.salts_inventory_update.inventory.InventoryExpansion;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerInventoryExpansionMixin {
    // HEAD also runs before vanilla enqueues a packet for the client thread.
    // Only the active listener's main-thread invocation may change the menu.
    @Inject(method = "handleContainerContent", at = @At("HEAD"))
    private void salts_inventory_update$ensureExpansionSlotsForContentPacket(ClientboundContainerSetContentPacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread() || client.getConnection() != (Object) this) return;
        LocalPlayer player = client.player;
        if (player != null && packet.getContainerId() == 0) {
            InventoryExpansion.ensurePlayerMenuCanReadSlotCount(player, packet.getItems().size());
        }
    }

    // The player menu still receives vanilla updates while desktop containers are open.
    // Some result slots ignore set(), relying on a separate screen-specific packet.
    @Inject(method = "handleContainerContent", at = @At("RETURN"))
    private void salts_inventory_update$restorePlayerResults(ClientboundContainerSetContentPacket packet, CallbackInfo ci) {
        if (packet.getContainerId() != 0) return;
        var menu = DesktopResultSnapshots.desktopPlayerMenu(this);
        if (menu != null) DesktopResultSnapshots.full(menu, packet.getItems());
    }

    @Inject(method = "handleContainerSetSlot", at = @At("RETURN"))
    private void salts_inventory_update$restorePlayerResult(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) {
        if (packet.getContainerId() != 0 || packet.getSlot() < 0) return;
        var menu = DesktopResultSnapshots.desktopPlayerMenu(this);
        if (menu != null) DesktopResultSnapshots.delta(menu, packet.getSlot(), packet.getItem());
    }

    @Inject(method = "handleContainerSetSlot", at = @At("HEAD"))
    private void salts_inventory_update$ensureExpansionSlotsForSlotPacket(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread() || client.getConnection() != (Object) this) return;
        LocalPlayer player = client.player;
        if (player != null && packet.getContainerId() == 0 && packet.getSlot() >= 0) {
            InventoryExpansion.ensurePlayerMenuCanReadSlotCount(player, packet.getSlot() + 1);
        }
    }
}
