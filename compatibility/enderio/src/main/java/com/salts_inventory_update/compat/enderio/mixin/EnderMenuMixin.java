package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.core.common.network.menu.ClientboundSyncSlotDataPacket;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.enderio.EnderMachines;
import com.salts_inventory_update.compat.enderio.MachineLayer;
import java.util.function.Supplier;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.enderio.core.common.menu.BaseEnderMenu", remap = false)
abstract class EnderMenuMixin implements MachineLayer {
    @Unique private boolean siu$hosted;
    @Override public void siu$host() { siu$hosted = true; }
    @Override public boolean siu$hosted() { return siu$hosted; }
    @Unique private java.util.function.BooleanSupplier siu$labels;
    @Override public void siu$trackLabels(java.util.function.BooleanSupplier labels) { siu$labels = labels; }
    @Override public boolean siu$labels() { return siu$labels != null && siu$labels.getAsBoolean(); }
    @Unique private Supplier<DesktopWindowBounds> siu$panel;

    @Override public void siu$setPanel(Supplier<DesktopWindowBounds> panel) { siu$panel = panel; }
    @Override public DesktopWindowBounds siu$panelBounds() { return siu$panel == null ? null : siu$panel.get(); }

    @Redirect(method = {"broadcastChanges", "sendAllDataToRemote"}, require = 2, at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private void siu$send(ServerPlayer player, CustomPacketPayload first, CustomPacketPayload... additional) {
        if (first instanceof ClientboundSyncSlotDataPacket fields
                && EnderMachines.forward(player, (AbstractContainerMenu) (Object) this, fields)) {
            for (var payload : additional) PacketDistributor.sendToPlayer(player, payload);
        } else PacketDistributor.sendToPlayer(player, first, additional);
    }
}
