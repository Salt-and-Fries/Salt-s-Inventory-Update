package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import net.blay09.mods.farmingforblockheads.menu.MarketClientMenu;
import net.blay09.mods.farmingforblockheads.network.MarketListMessage;
import net.blay09.mods.farmingforblockheads.network.MarketSelectMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class MarketView extends FarmWindows.Market {
    private final SessionFragments stream = new SessionFragments();

    public static boolean send(Object message) {
        return message instanceof MarketSelectMessage select && DesktopClientApi.sendNativePayload(MarketClientMenu.class,
                MarketSessions.SELECT, () -> MarketSessions.encode(buf -> MarketSelectMessage.encode(select, buf)));
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        stream.clear();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] fragment) {
        var player = context.minecraft().player;
        if (!MarketSessions.LIST.equals(channel) || player == null || !(context.model() instanceof MarketClientMenu)
                || context.sessionId() != context.model().containerId) return;
        var bytes = stream.receive(fragment);
        if (bytes == null) return;
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        var previous = player.containerMenu;
        player.containerMenu = context.model();
        try {
            var list = MarketListMessage.decode(data);
            if (data.isReadable()) throw new IllegalArgumentException("Trailing market catalog bytes");
            MarketListMessage.handle(player, list);
        } finally {
            player.containerMenu = previous;
            data.release();
        }
    }
}
