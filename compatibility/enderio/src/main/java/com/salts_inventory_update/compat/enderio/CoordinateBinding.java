package com.salts_inventory_update.compat.enderio;

import com.enderio.enderio.content.tools.coordinate_selector.CoordinateMenu;
import com.enderio.enderio.foundation.network.packets.ServerboundUpdateCoordinateSelectionNameMenuPacket;
import com.enderio.enderio.init.EIOItems;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.enderio.mixin.CoordinateAccess;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The original menu consumes paper once on removal for selectors, and updates
 * an existing printout in place. Keep both actions on the server. */
final class CoordinateBinding {
    static final String MENU = "enderio:coordinate";

    private CoordinateBinding() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        NativeMenuSupport.bindNative(type, true);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return menu instanceof CoordinateMenu;
            }
        });
        DesktopItemSources.register(type, (player, menu) -> {
            boolean printout = ((CoordinateAccess) menu).siu$printout();
            var item = printout ? EIOItems.LOCATION_PRINTOUT.get() : EIOItems.COORDINATE_SELECTOR.get();
            var held = player.getMainHandItem();
            int slot = Inventory.SLOT_OFFHAND;
            if (held.is(item)) {
                for (int i = 0; i < 9; i++) {
                    if (held == player.getInventory().getItem(i)) {
                        slot = i;
                        break;
                    }
                }
            }
            var stack = player.getInventory().getItem(slot);
            if (!stack.is(item)) throw new IllegalStateException("Coordinate source is no longer held");
            return new DesktopItemSources.Source(slot, MENU + "/" + slot, stack, candidate -> candidate.is(item));
        });
        DesktopServerApi.registerNativePayload(type, ServerboundUpdateCoordinateSelectionNameMenuPacket.TYPE.id(), context -> {
            if (!context.visible() || !(context.menu() instanceof CoordinateMenu menu)
                    || !menu.stillValid(context.player())) return;
            var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    ServerboundUpdateCoordinateSelectionNameMenuPacket.STREAM_CODEC, context.data());
            if (packet.containerId() != menu.containerId || packet.name().length() > 50) {
                context.reject("Invalid coordinate name or editor");
                return;
            }
            menu.updateName(packet.name(), context.player());
            context.broadcastChanges();
        });
    }
}
