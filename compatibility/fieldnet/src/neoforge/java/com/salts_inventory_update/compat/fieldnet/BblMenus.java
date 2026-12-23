package com.salts_inventory_update.compat.fieldnet;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

public final class BblMenus {
    static final List<String> PAGES = List.of("exporter", "importer", "config", "distributor",
            "importer_exporter", "item_filter", "router_manager");

    private BblMenus() {}

    static String id(String page) { return "routers:" + page + "_menu"; }

    public static void bind() {
        var slots = new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return BblControls.virtual(slot);
            }
        };
        for (String page : PAGES) {
            var type = NativeMenuSupport.type(id(page));
            if (type == null) continue;
            NativeMenuSupport.bindNative(type, true, slots, null);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            BblControls.install(page, type);
        }
    }

    static <P extends CustomPacketPayload> void route(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<RegistryFriendlyByteBuf, P> codec,
            IPayloadHandler<P> handler, BiPredicate<AbstractContainerMenu, P> allowed) {
        DesktopServerApi.registerNativePayload(type, channel.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var menu = context.menu();
            if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
            var request = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            if (!allowed.test(menu, request)) {
                context.reject("Invalid router control or target");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(), () ->
                    handler.handle(request, new ServerPayloadContext(player.connection, channel.id())));
            context.broadcastChanges();
        });
    }

    static boolean matches(AbstractContainerMenu menu, int index, Class<?> kind) {
        return index >= 0 && index < menu.slots.size() && kind.isInstance(menu.getSlot(index))
                && menu.getSlot(index).isActive();
    }
}
