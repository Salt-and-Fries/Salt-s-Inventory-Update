package com.salts_inventory_update.compat.engineering;

import blusunrize.immersiveengineering.common.gui.IEContainerMenu;
import blusunrize.immersiveengineering.common.gui.IScreenMessageReceive;
import blusunrize.immersiveengineering.common.network.MessageContainerData;
import blusunrize.immersiveengineering.common.network.MessageContainerUpdate;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class EngineeringWire {
    private EngineeringWire() {}

    static byte[] encode(MessageContainerData data, ServerPlayer player) {
        return DesktopPayloadCodecs.encode(player.registryAccess(), MessageContainerData.CODEC, data);
    }

    static void receive(IEContainerMenu menu, RegistryAccess registries, byte[] data) {
        menu.receiveSync(DesktopPayloadCodecs.decode(registries, MessageContainerData.CODEC, data).synced());
    }

    static boolean update(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var update = DesktopPayloadCodecs.decode(context.player().registryAccess(), MessageContainerUpdate.CODEC, context.data());
        if (update.windowId() != context.menu().containerId || !(context.menu() instanceof IScreenMessageReceive target)) return false;
        target.receiveMessageFromScreen(update.nbt());
        return true;
    }
}
