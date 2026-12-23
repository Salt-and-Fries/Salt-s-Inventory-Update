package com.salts_inventory_update.compat.jewelry.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.compat.jewelry.JewelryStation;
import io.redspace.ironsjewelry.block.jewelcrafting_station.JewelcraftingStationMenu;
import io.redspace.ironsjewelry.core.data.PatternDefinition;
import io.redspace.ironsjewelry.network.packets.SyncJewelcraftingSlotStates;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "io.redspace.ironsjewelry.block.jewelcrafting_station.JewelcraftingStationMenu", remap = false)
public abstract class JewelryMenuMixin implements JewelryStation {
    @Unique private DesktopServerPayloadContext<AbstractContainerMenu> siu$selection;
    @Unique private int siu$previewWidth;
    @Unique private int siu$previewHeight;

    @Override public void siu$previewSize(int width, int height) {
        siu$previewWidth = width;
        siu$previewHeight = height;
    }
    @Override public int siu$previewWidth() { return siu$previewWidth; }
    @Override public int siu$previewHeight() { return siu$previewHeight; }

    @Invoker("validateAvailablePattern")
    protected abstract boolean siu$unlocked(Holder<PatternDefinition> pattern);

    @Override public void siu$selectPattern(DesktopServerPayloadContext<AbstractContainerMenu> context,
                                             Holder<PatternDefinition> pattern) {
        // Native handleSetPattern clears inputs before checking unlocks. Refuse invalid requests first.
        if (siu$selection != null || context.menu() != (Object) this || !siu$unlocked(pattern)) return;
        siu$selection = context;
        try {
            ((JewelcraftingStationMenu) (Object) this).handleSetPattern(pattern);
            context.broadcastChanges();
        } finally {
            siu$selection = null;
        }
    }

    // Native sync has no menu id and targets Minecraft.screen. Keep the exact codec, on this session.
    @WrapOperation(method = "handleSetPattern", at = @At(value = "INVOKE", target =
        "Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;"
        + "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;"
        + "[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"), remap = false)
    private void siu$routeReply(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload[] extra,
                                Operation<Void> original) {
        if (siu$selection != null && siu$selection.player() == player && extra.length == 0
                && payload instanceof SyncJewelcraftingSlotStates positions) {
            siu$selection.sendToClient(positions.type().id(), positions, SyncJewelcraftingSlotStates.STREAM_CODEC);
        } else {
            original.call(player, payload, extra);
        }
    }
}
