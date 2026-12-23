package com.salts_inventory_update.compat.jewelry;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import io.redspace.ironsjewelry.block.jewelcrafting_station.JewelcraftingStationScreen;
import io.redspace.ironsjewelry.network.packets.SyncJewelcraftingSlotStates;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class JewelryWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final DesktopWindowBounds WORK = new DesktopWindowBounds(46, 8, 151, 70);
    private static final DesktopWindowBounds PATTERNS = new DesktopWindowBounds(0, 12, 34, 154);

    public static void initializeClient() {
        NativeWindowPolish.installTemplate(JewelryMenu.MOD, JewelryMenu.MENU, JewelryTemplate::new);
        DesktopClientApi.onClientStarted(client -> JewelryMenu.register());
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return context.originalTitle();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // Keep felt, all dynamic sockets (up to four columns, three rows) and result on one transform.
        int width = Math.max(WORK.width(), context.fontWidth(title(context)) + 36);
        var layout = DesktopNativeLayout.builder().canvas(width, WORK.height()).scrollable(false)
            .keep("jewelcrafting", WORK, (width - WORK.width()) / 2, 0)
            .exterior("patterns", PATTERNS, -35, 7)
            .exterior("rail-cap", new DesktopWindowBounds(0, 0, 34, 4), -35, 3)
            .exterior("rail-edge", new DesktopWindowBounds(202, 8, 4, 158), -1, 3);
        var station = (JewelryStation) context.model();
        if (station.siu$previewWidth() > 0) {
            var info = new DesktopWindowBounds(206, 0, station.siu$previewWidth(), station.siu$previewHeight());
            layout.region(new DesktopNativeRegion("preview", info, context.windowWidth() + 2, 4,
                false, List.of(), true));
        }
        return layout.build();
    }

    final void receive(DesktopWindowContext<AbstractContainerMenu, Void> context, Object channel, byte[] data) {
        if (!(context instanceof DesktopNativeContext<?, ?> nativeContext)
                || !SyncJewelcraftingSlotStates.TYPE.id().equals(channel)) return;
        var slots = DesktopPayloadCodecs.decode(context.minecraft().player.registryAccess(),
            SyncJewelcraftingSlotStates.STREAM_CODEC, data);
        nativeContext.runNativeAction(screen -> {
            var station = (JewelcraftingStationScreen) screen;
            if (station.getMenu() == context.model()) station.handleSlotSync(slots);
        });
    }
}
