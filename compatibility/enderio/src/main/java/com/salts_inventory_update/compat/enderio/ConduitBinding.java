package com.salts_inventory_update.compat.enderio;

import com.enderio.enderio.content.conduits.menu.ConduitMenu;
import com.enderio.enderio.content.filters.AbstractFilterMenu;
import com.enderio.enderio.foundation.network.packets.ClientboundConduitExtraGuiDataPacket;
import com.enderio.enderio.foundation.network.packets.ClientboundConduitListPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundOpenConduitFilterMenu;
import com.enderio.enderio.foundation.network.packets.SetConduitConnectionConfigPacket;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Keep the entire side editor, its active conduit tab and its filter editor
 * in one detached session. The bundle is the authority for valid connections. */
public final class ConduitBinding {
    static final String TAB = "siu_conduit_tab";
    static final String BACK = "siu_conduit_back";

    private ConduitBinding() {}

    static void bind(MenuType<?> type) {
        DesktopMenuBindings.register(type, menu -> menu.slots.size(), true, (player, menu, data) -> {
            var conduit = (ConduitMenu) menu;
            return DesktopSessions.blockSourceKey(player, conduit.getBlockPos()) + "/" + conduit.getSide().getName();
        });
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerNativePayload(type, SetConduitConnectionConfigPacket.TYPE.id(), context -> {
            if (!(context.menu() instanceof ConduitMenu menu) || !context.visible()
                    || context.player().isSpectator() || !menu.stillValid(context.player())) return;
            var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    SetConduitConnectionConfigPacket.STREAM_CODEC, context.data());
            if (packet.containerId() != menu.containerId || packet.connectionConfig().type() != menu.connectionConfigType()) {
                context.reject("Conduit configuration no longer matches the selected tab");
                return;
            }
            menu.handleConnectionConfigUpdate(packet);
            context.broadcastChanges();
        });
        DesktopServerApi.registerNativePayload(type, ServerboundOpenConduitFilterMenu.TYPE.id(), context -> {
            if (!(context.menu() instanceof ConduitMenu menu) || !context.visible()
                    || context.player().isSpectator() || !menu.stillValid(context.player())) return;
            var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    ServerboundOpenConduitFilterMenu.STREAM_CODEC, context.data());
            var storage = menu.getConduitInventory();
            if (packet.containerId() != menu.containerId || storage == null || packet.slot() < 0
                    || packet.slot() >= storage.getSlots() || storage.getStackInSlot(packet.slot()).isEmpty()) {
                context.reject("No filter on this connection");
                return;
            }
            DesktopSessions.withSessionTransition(context.player(), context.sessionId(), () -> menu.tryOpenFilterMenu(packet.slot()));
        });
        DesktopServerApi.registerNativePayload(type, ServerboundOpenConduitFilterMenu.TYPE.id().withPath(TAB), context -> {
            if (!(context.menu() instanceof ConduitMenu menu) || !context.visible() || !menu.stillValid(context.player())) return;
            var data = context.data();
            var connected = menu.getConnectedConduits();
            if (data.length != 1 || data[0] < 0 || data[0] >= connected.size()) {
                context.reject("Unknown conduit tab");
                return;
            }
            if (connected.get(data[0]) != menu.getConduit())
                DesktopSessions.withSessionTransition(context.player(), context.sessionId(), () ->
                        menu.clickMenuButton(context.player(), ConduitMenu.BUTTON_CHANGE_CONDUIT_START_ID + data[0]));
        });
    }

    static void bindBack(MenuType<?> type) {
        DesktopServerApi.registerNativePayload(type, ServerboundOpenConduitFilterMenu.TYPE.id().withPath(BACK), context -> {
            if (!(context.menu() instanceof AbstractFilterMenu<?> menu) || !context.visible()
                    || !menu.stillValid(context.player()) || context.data().length != 0
                    || EnderMachines.handFilter(menu, context.player())) return;
            DesktopSessions.withSessionTransition(context.player(), context.sessionId(),
                    () -> menu.clickMenuButton(context.player(), AbstractFilterMenu.BACK_BUTTON_ID));
        });
    }

    static void receive(ConduitMenu menu, net.minecraft.world.entity.player.Player player,
                        CustomPacketPayload.Type<?> type, byte[] data) {
        if (type == SetConduitConnectionConfigPacket.TYPE) {
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), SetConduitConnectionConfigPacket.STREAM_CODEC, data);
            if (packet.containerId() == menu.containerId && packet.connectionConfig().type() == menu.connectionConfigType())
                menu.handleConnectionConfigUpdate(packet);
        } else if (type == ClientboundConduitListPacket.TYPE) {
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), ClientboundConduitListPacket.STREAM_CODEC, data);
            if (packet.containerId() == menu.containerId) menu.setConnectedConduits(packet.conduits());
        } else if (type == ClientboundConduitExtraGuiDataPacket.TYPE) {
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), ClientboundConduitExtraGuiDataPacket.STREAM_CODEC, data);
            if (packet.containerId() == menu.containerId) menu.setExtraGuiData(packet.extraGuiData());
        }
    }

    static final java.util.List<CustomPacketPayload.Type<?>> UPDATES = java.util.List.of(
            SetConduitConnectionConfigPacket.TYPE, ClientboundConduitListPacket.TYPE, ClientboundConduitExtraGuiDataPacket.TYPE);

    public static boolean forward(ServerPlayer player, AbstractContainerMenu menu, CustomPacketPayload packet) {
        if (DesktopSessions.activeNetworkMenu(player).orElse(null) != menu) return false;
        byte[] data;
        if (packet instanceof SetConduitConnectionConfigPacket config && config.containerId() == menu.containerId)
            data = DesktopPayloadCodecs.encode(player.registryAccess(), SetConduitConnectionConfigPacket.STREAM_CODEC, config);
        else if (packet instanceof ClientboundConduitListPacket list && list.containerId() == menu.containerId)
            data = DesktopPayloadCodecs.encode(player.registryAccess(), ClientboundConduitListPacket.STREAM_CODEC, list);
        else if (packet instanceof ClientboundConduitExtraGuiDataPacket extra && extra.containerId() == menu.containerId)
            data = DesktopPayloadCodecs.encode(player.registryAccess(), ClientboundConduitExtraGuiDataPacket.STREAM_CODEC, extra);
        else return false;
        return DesktopSessions.sendSessionPayload(player, DesktopSessions.activeNetworkSessionId(player), packet.type().id(), data);
    }
}
