package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.nativewindows.EnderStationLayout;
import com.salts_inventory_update.compat.nativewindows.MockupNativeTemplate;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class ForgeEnderClient {
    private ForgeEnderClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("enderio", () -> {
            var types = ForgeMachines.bind();
            for (var type : types) {
                DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
                    var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
                    try {
                        return type.create(id, player.getInventory(), buffer);
                    } finally {
                        buffer.release();
                    }
                });
            }
            DesktopClientApi.registerNativeMatcher(ResourceIds.of("salts_inventory_compat", "enderio/machines"),
                    100, types, lookup -> true, lookup -> new Station(lookup.menu()));
        }));
    }

    private static final class Station extends MockupNativeTemplate<Void> {
        Station(AbstractContainerMenu menu) {
            super(view -> EnderStationLayout.build(view, view.screenType().endsWith("VacuumChestScreen"),
                    id -> menu.getSlot(id).getContainerSlot() >= 36,
                    view.widgets().stream().filter(DesktopNativeView.Widget::visible)
                            .filter(widget -> widget.type().endsWith(".IOConfigWidget"))
                            .map(DesktopNativeView.Widget::bounds).findFirst().orElse(null)));
        }

        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
            return context.model().getSlot(id).getContainerSlot() >= 36;
        }
    }
}
