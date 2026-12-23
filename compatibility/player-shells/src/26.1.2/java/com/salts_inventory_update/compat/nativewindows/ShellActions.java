package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.ultramega.playershells.container.ShellForgeContainerMenu;
import com.ultramega.playershells.packet.c2s.RenameShellPacket;
import com.ultramega.playershells.packet.c2s.ShellButtonPressedPacket;
import com.ultramega.playershells.storage.ShellSavedData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class ShellActions {
    private ShellActions() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, ShellButtonPressedPacket.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (!(context.menu() instanceof ShellForgeContainerMenu menu) || !ShellMachines.active(context, menu)) return;
            var action = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    ShellButtonPressedPacket.STREAM_CODEC, context.data());
            var block = menu.getBlockEntity();
            if (block.getBlockPos().equals(action.shellForgePos())) block.shellButtonPressed(action.confirmedShell());
        });
        DesktopServerApi.registerNativePayload(type, RenameShellPacket.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (!(context.menu() instanceof ShellForgeContainerMenu menu) || !ShellMachines.active(context, menu)) return;
            var player = context.player();
            var action = DesktopPayloadCodecs.decode(player.registryAccess(), RenameShellPacket.STREAM_CODEC, context.data());
            if (menu.containerId == action.containerId()
                    && menu.getBlockEntity().canRenameShell(player.getUUID(), action.shellUuid()))
                ShellSavedData.getShellData(player.level()).renameShell(player.getUUID(), action.shellUuid(), action.name());
        });
    }
}
