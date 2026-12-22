package com.salts_inventory_update.compat.enderio;

import com.enderio.core.common.menu.BaseEnderMenu;
import com.enderio.core.common.network.menu.ClientboundSyncSlotDataPacket;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.nativewindows.EnderStationLayout;
import com.salts_inventory_update.compat.nativewindows.MockupNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.Unpooled;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.chat.Component;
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
            for (var path : EnderMachines.FILTERS) {
                var type = NativeMenuSupport.type("enderio:" + path);
                if (type != null) types.add(type);
            }
            DesktopClientApi.registerNativeMatcher(EnderTemplate.ID, 100, types, lookup -> true,
                    lookup -> lookup.menu() instanceof MachineLayer layer
                            ? new EnderTemplate(layer) : new RedstoneFilter());
        }));
    }

    private static final class RedstoneFilter extends MockupNativeTemplate<Void> {
        RedstoneFilter() {
            super(view -> EnderStationLayout.build(view, false, id -> false, null));
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            var player = context.minecraft().player;
            return player != null && context.originalTitle().getString().isBlank()
                    ? player.getMainHandItem().getHoverName() : context.originalTitle();
        }
    }

    abstract static class MachineTemplate extends MockupNativeTemplate<Void> {
        MachineTemplate(MachineLayer layer) {
            super(view -> layout(view, layer));
            layer.siu$host();
        }

        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
            return context.model().getSlot(id).getContainerSlot() >= 36;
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
        var menu = (AbstractContainerMenu) layer;
        if (EnderMachines.isFilter(menu)) {
            // The native back arrow is inset only 3px. Keep it whole, alongside all toggle rows.
            int bottom = view.slots().stream().filter(DesktopNativeView.Slot::player)
                    .mapToInt(slot -> slot.bounds().y()).min().orElseThrow();
            var area = new com.salts_inventory_update.api.client.desktop.DesktopWindowBounds(
                    3, 3, view.imageBounds().width() - 6, bottom - 4);
            return DesktopNativeLayout.builder().keep("filter", area, 0, 0).build();
        }
        return EnderStationLayout.build(view, layer.siu$labels(),
                id -> menu.getSlot(id).getContainerSlot() >= 36, layer.siu$panelBounds());
    }
}
