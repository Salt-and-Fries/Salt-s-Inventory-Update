package com.salts_inventory_update.compat.pneumatic;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import io.netty.buffer.ByteBuf;
import java.util.function.BiConsumer;
import me.desht.pneumaticcraft.common.hacking.secstation.ISimulationController;
import me.desht.pneumaticcraft.common.inventory.AbstractPneumaticCraftMenu;
import me.desht.pneumaticcraft.common.inventory.SecurityStationHackingMenu;
import me.desht.pneumaticcraft.common.inventory.LogisticsMenu;
import me.desht.pneumaticcraft.common.network.PacketGuiButton;
import me.desht.pneumaticcraft.common.network.PacketSyncSmartChest;
import me.desht.pneumaticcraft.common.network.PacketUpdateGui;
import me.desht.pneumaticcraft.common.network.PacketUpdateTextfield;
import me.desht.pneumaticcraft.common.network.SyncedField;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

final class PneumaticWire {
    static final ResourceLocation UPDATE = PacketUpdateGui.TYPE.id();

    static final ResourceLocation FRAME = me.desht.pneumaticcraft.common.network.PacketSyncSemiblock.TYPE.id();

    private PneumaticWire() {}

    static net.minecraft.world.level.block.entity.BlockEntity station(SecurityStationHackingMenu board) {
        return board.blockEntity;
    }

    static ISimulationController simulation(SecurityStationHackingMenu board) {
        return board.blockEntity == null ? null : board.blockEntity.getSimulationController();
    }

    static net.neoforged.neoforge.fluids.FluidStack filter(net.minecraft.world.level.material.Fluid selected) {
        return new net.neoforged.neoforge.fluids.FluidStack(selected, 1000);
    }

    static void applyFrame(LogisticsMenu menu, Player player, FriendlyByteBuf bytes) {
        var payload = (RegistryFriendlyByteBuf) bytes;
        if (menu.isItemContainer()) menu.syncSemiblockItemFromClient(player, payload);
        else menu.logistics.readFromBuf(payload);
    }

    static FriendlyByteBuf buffer(ByteBuf data, Player player) {
        return DesktopPayloadCodecs.wrap(data, player.registryAccess());
    }

    static void write(FriendlyByteBuf bytes, int index, SyncedField<?> field) {
        PacketUpdateGui.STREAM_CODEC.encode((RegistryFriendlyByteBuf) bytes, PacketUpdateGui.create(index, field));
    }

    static void read(FriendlyByteBuf bytes, AbstractPneumaticCraftMenu<?> menu) {
        var update = PacketUpdateGui.STREAM_CODEC.decode((RegistryFriendlyByteBuf) bytes);
        menu.updateField(update.syncId(), update.fieldValue());
    }

    static void bind(String name, MenuType<AbstractContainerMenu> type) {
        accept(type, PacketGuiButton.TYPE, PacketGuiButton.STREAM_CODEC, PacketGuiButton::handle);
        if (PneumaticMachines.editsText(name))
            accept(type, PacketUpdateTextfield.TYPE, PacketUpdateTextfield.STREAM_CODEC, PacketUpdateTextfield::handle);
        if (name.equals("smart_chest"))
            accept(type, PacketSyncSmartChest.TYPE, PacketSyncSmartChest.STREAM_CODEC, PacketSyncSmartChest::handle);
    }

    private static <P extends CustomPacketPayload> void accept(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> id, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            BiConsumer<P, IPayloadContext> handler) {
        DesktopServerApi.registerNativePayload(type, id.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            var nativeContext = new ServerPayloadContext(player.connection, id.id());
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> handler.accept(packet, nativeContext));
            context.broadcastChanges();
        });
    }
}
