package com.salts_inventory_update.compat.enderio;

import com.enderio.core.common.menu.BaseEnderMenu;
import com.enderio.core.common.network.menu.ClientboundSyncSlotDataPacket;
import com.enderio.core.common.network.menu.ServerboundSetSyncSlotDataPacket;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** EnderCore combines machine fields, energy and editable settings in its own slot protocol. */
public final class EnderMachines {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    static final List<String> STATIONS = List.of(
            "alloy_smelter", "sag_mill", "stirling_generator", "wired_charger", "wireless_charger",
            "fluid_tank", "painting_machine", "slice_n_splice", "soul_binder", "soul_engine", "crafter",
            "powered_spawner", "enchanter", "impulse_hopper", "vacuum_chest", "xp_vacuum", "vat",
            "capacitor_bank", "farming_station", "drain", "niard", "attractor_obelisk", "aversion_obelisk",
            "inhibitor_obelisk", "relocator_obelisk", "weather_obelisk", "xp_obelisk", "travel_anchor");

    private EnderMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("enderio", EnderMachines::bind));
    }

    static void bind() {
        for (var path : STATIONS) {
            var type = NativeMenuSupport.type("enderio:" + path);
            if (type == null || !BOUND.add(type)) continue;
            NativeMenuSupport.bindNative(type, true);
            DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                    return menu instanceof BaseEnderMenu;
                }

                @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
                    return true;
                }
            });
            DesktopServerApi.registerNativePayload(type, ServerboundSetSyncSlotDataPacket.TYPE.id(), context -> {
                if (!context.visible() || !(context.menu() instanceof BaseEnderMenu menu)
                        || !menu.stillValid(context.player())) return;
                var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                        ServerboundSetSyncSlotDataPacket.STREAM_CODEC, context.data());
                if (packet.containerId() != menu.containerId || packet.index() < 0) {
                    context.reject("Ender IO setting belongs to a different menu or slot");
                    return;
                }
                // The publisher distinguishes editable slots from the larger read-only list.
                menu.serverHandleIncomingPayload(packet.index(), packet.payload());
                context.broadcastChanges();
            });
        }
    }

    public static boolean forward(ServerPlayer player, AbstractContainerMenu menu, ClientboundSyncSlotDataPacket update) {
        if (DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !BOUND.contains(menu.getType()) || update.containerId() != menu.containerId) return false;
        var bytes = DesktopPayloadCodecs.encode(player.registryAccess(), ClientboundSyncSlotDataPacket.STREAM_CODEC, update);
        return DesktopSessions.sendSessionPayload(player, DesktopSessions.activeNetworkSessionId(player),
                update.type().id(), bytes);
    }
}
