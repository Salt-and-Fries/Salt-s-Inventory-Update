package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.ResourceIds;
import java.nio.ByteBuffer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class FramedPackets {
    private FramedPackets() {}

    static void register(MenuType<AbstractContainerMenu> type, boolean manual) {
        String owner = "xfacthd.framedblocks.common.menu."
                + (manual ? "FramingSawMenu" : "PoweredFramingSawMenu");
        DesktopServerApi.registerNativePayload(type, ResourceIds.of(FramedMenus.MOD, "main"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            // SelectFramingSawRecipePacket in FramedBlocks 9 is message 3,
            // followed by two fixed-width integers. Both saws own this verb.
            byte[] data = context.data();
            if (data.length != 9 || data[0] != 3) {
                context.reject("Unexpected framing saw selection");
                return;
            }
            var packet = ByteBuffer.wrap(data, 1, 8);
            var menu = context.menu();
            if (menu.getClass().getName().equals(owner) && FramedMenus.active(context, packet.getInt()))
                menu.clickMenuButton(context.player(), packet.getInt());
        });
    }
}
