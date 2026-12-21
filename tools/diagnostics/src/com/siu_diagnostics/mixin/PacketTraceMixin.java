package com.siu_diagnostics.mixin;

import com.siu_diagnostics.HistoryRecorder;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Build translates these method names to the exact 1.20.1 intermediary mapping.
 * Tail-only observations run after vanilla's client-thread handoff. */
@Mixin(ClientPacketListener.class)
public abstract class PacketTraceMixin {
    @Inject(method = "handleContainerSetSlot", at = @At("TAIL"), remap = false, require = 0)
    private void siuDiagnostics$slot(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) { HistoryRecorder.slotPacket(packet); }
    @Inject(method = "handleContainerContent", at = @At("TAIL"), remap = false, require = 0)
    private void siuDiagnostics$content(ClientboundContainerSetContentPacket packet, CallbackInfo ci) { HistoryRecorder.contentPacket(packet); }
    @Inject(method = "handleOpenScreen", at = @At("TAIL"), remap = false, require = 0)
    private void siuDiagnostics$open(ClientboundOpenScreenPacket packet, CallbackInfo ci) { HistoryRecorder.openPacket(packet); }
    @Inject(method = "handleContainerClose", at = @At("TAIL"), remap = false, require = 0)
    private void siuDiagnostics$close(ClientboundContainerClosePacket packet, CallbackInfo ci) { HistoryRecorder.closePacket(packet); }
}
