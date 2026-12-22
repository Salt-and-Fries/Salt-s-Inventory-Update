package com.salts_inventory_update.compat.enderio;

import com.enderio.core.common.menu.BaseEnderMenu;
import com.enderio.core.common.network.menu.ClientboundSyncSlotDataPacket;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.nativewindows.MockupNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.Unpooled;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class EnderClient {
    private EnderClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("enderio", () -> {
            EnderMachines.bind();
            Set<MenuType<?>> types = new HashSet<>();
            for (var path : EnderMachines.STATIONS) {
                var type = NativeMenuSupport.type("enderio:" + path);
                if (type == null) continue;
                types.add(type);
                // EnderCore's menu factory reads the owning block position. The two-argument
                // vanilla factory passes null, even when the server supplied that position.
                DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
                    var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
                    try {
                        return type.create(id, player.getInventory(), buffer);
                    } finally {
                        buffer.release();
                    }
                });
            }
            DesktopClientApi.registerNativeMatcher(EnderTemplate.ID, 100, types,
                    lookup -> lookup.menu() instanceof BaseEnderMenu,
                    lookup -> new EnderTemplate((MachineLayer) lookup.menu()));
        }));
    }

    abstract static class MachineTemplate extends MockupNativeTemplate<Void> {
        MachineTemplate(MachineLayer layer) {
            super(view -> layout(view, layer));
        }

        @Override public String layoutRevision(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            return ((MachineLayer) context.model()).siu$panelBounds() == null ? "machine" : "io";
        }

        final void sync(DesktopWindowContext<AbstractContainerMenu, Void> context, byte[] data) {
            var player = context.minecraft().player;
            if (player == null || !(context.model() instanceof BaseEnderMenu menu)) return;
            var update = DesktopPayloadCodecs.decode(player.registryAccess(), ClientboundSyncSlotDataPacket.STREAM_CODEC, data);
            if (update.containerId() != menu.containerId) return;
            for (var pair : update.payloads()) menu.clientHandleIncomingPayload(pair.index(), pair.payload());
        }
    }

    private static DesktopNativeLayout layout(DesktopNativeView view, MachineLayer layer) {
        var image = view.imageBounds();
        // Only some stations print a title and an inventory caption. The others use that
        // same space for real buttons and energy gauges.
        boolean labelled = layer.siu$labels();
        int top = labelled ? 17 : 4;
        int player = view.slots().stream().filter(DesktopNativeView.Slot::player)
                .mapToInt(slot -> slot.bounds().y()).min().orElse(image.height());
        int bottom = player - (labelled ? 12 : 4);
        for (var slot : view.slots()) {
            if (slot.player() || !slot.active()) continue;
            var box = slot.bounds();
            top = Math.min(top, box.y());
            bottom = Math.max(bottom, box.y() + box.height());
        }
        var panel = layer.siu$panelBounds();
        boolean below = panel != null && panel.y() >= top && panel.y() + panel.height() > player;
        if (below) bottom = Math.min(bottom, panel.y());
        var body = new DesktopWindowBounds(4, top, image.width() - 8, bottom - top);
        var layout = DesktopNativeLayout.builder().keep("station", body, 0, 0);
        // XP Obelisk replaces the body in place. Other I/O scenes replace the
        // native inventory, which is omitted from a desktop machine window.
        if (below) layout.keep("io", panel, panel.x() - body.x(), body.height() + 3);
        return layout.build();
    }
}
