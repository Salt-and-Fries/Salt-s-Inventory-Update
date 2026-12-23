package com.salts_inventory_update.compat.jewelry;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class JewelryTemplate extends JewelryWindow {
    /** Matches the station's renderTooltipInternal, including the eight-pixel frame. */
    public static int previewHeight(java.util.List<net.minecraft.network.chat.Component> lines) {
        return 8 + lines.size() * 9 + (lines.size() > 1 ? 2 : 0);
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        Identifier channel, byte[] data) {
        receive(context, channel, data);
    }
}
