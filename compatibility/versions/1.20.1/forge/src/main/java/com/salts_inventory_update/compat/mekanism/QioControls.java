package com.salts_inventory_update.compat.mekanism;

import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.to_server.PacketQIOClearCraftingWindow;
import mekanism.common.network.to_server.PacketQIOFillCraftingWindow;
import mekanism.common.network.to_server.PacketQIOItemViewerSlotInteract;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class QioControls {
    private QioControls() {}

    static boolean canRead(ServerPlayer player, QIOFrequency frequency) {
        return frequency.isPublic() || frequency.ownerMatches(player.getUUID());
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        // Forge opens the viewer with a position or held stack only. The
        // session takes over the subsequent bulk request in opened().
        action(type, PacketQIOItemViewerSlotInteract.class, PacketQIOItemViewerSlotInteract::decode);
        action(type, PacketQIOClearCraftingWindow.class, PacketQIOClearCraftingWindow::decode);
        action(type, PacketQIOFillCraftingWindow.class, PacketQIOFillCraftingWindow::decode);
    }

    private static <P extends IMekanismPacket> void action(MenuType<AbstractContainerMenu> type,
            Class<P> packetType, Function<FriendlyByteBuf, P> decoder) {
        MachinePackets.bind(type, packetType, decoder, (context, packet) -> {
            var player = context.player();
            QioDashboard.interact(context, () -> MachinePackets.invoke(player, packet));
        });
    }
}
