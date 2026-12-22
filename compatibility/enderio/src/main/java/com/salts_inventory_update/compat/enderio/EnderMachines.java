package com.salts_inventory_update.compat.enderio;

import com.enderio.core.common.menu.BaseEnderMenu;
import com.enderio.core.common.network.menu.ClientboundSyncSlotDataPacket;
import com.enderio.core.common.network.menu.ServerboundSetSyncSlotDataPacket;
import com.enderio.enderio.content.filters.FilterSlot;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** EnderCore combines machine fields, energy and editable settings in its own slot protocol. */
public final class EnderMachines {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    static final Set<String> FILTERS = Set.of("basic_item_filter", "advanced_item_filter", "big_item_filter",
            "big_advanced_item_filter", "limited_item_filter", "basic_fluid_filter", "basic_soul_filter",
            "redstone_timer_filter", "redstone_count_filter", "redstone_and_filter", "chemical_filter");
    private static final Set<String> CHANNEL_ITEMS = Set.of("redstone_or_filter", "redstone_nor_filter",
            "redstone_and_filter", "redstone_nand_filter", "redstone_xor_filter", "redstone_xnor_filter");
    static final List<String> STATIONS = List.of(
            "alloy_smelter", "sag_mill", "stirling_generator", "wired_charger", "wireless_charger",
            "fluid_tank", "painting_machine", "slice_n_splice", "soul_binder", "soul_engine", "crafter",
            "powered_spawner", "enchanter", "impulse_hopper", "vacuum_chest", "xp_vacuum", "vat",
            "capacitor_bank", "farming_station", "drain", "niard", "attractor_obelisk", "aversion_obelisk",
            "inhibitor_obelisk", "relocator_obelisk", "weather_obelisk", "xp_obelisk", "travel_anchor", "conduit");

    private EnderMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("enderio", EnderMachines::bind));
    }

    static void bind() {
        for (var path : STATIONS) bind(path, false);
        for (var path : FILTERS) bind(path, true);
        var coordinates = NativeMenuSupport.type(CoordinateBinding.MENU);
        if (coordinates != null && BOUND.add(coordinates)) CoordinateBinding.bind(coordinates);
    }

    private static void bind(String path, boolean filter) {
        var type = NativeMenuSupport.type("enderio:" + path);
        if (type == null || !BOUND.add(type)) return;
        boolean redstone = path.startsWith("redstone_");
        if (filter) {
            NativeMenuSupport.bindNative(type, false, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                @Override public boolean isVirtualSlot(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot) {
                    return slot instanceof FilterSlot<?>;
                }
            }, null);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            registerSource(type, path);
            if (!redstone) ConduitBinding.bindBack(type);
        } else if (path.equals("conduit")) {
            ConduitBinding.bind(type);
        } else NativeMenuSupport.bindNative(type, true);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return redstone || menu instanceof BaseEnderMenu;
            }

            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
                return true;
            }
        });
        // Redstone filters use the selected stack's capability and have no EnderCore fields.
        if (redstone) {
            RedstoneBinding.bind(type, path);
            return;
        }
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

    static boolean isFilter(AbstractContainerMenu menu) {
        return FILTERS.contains(BuiltInRegistries.MENU.getKey(menu.getType()).getPath());
    }

    static boolean handFilter(AbstractContainerMenu menu, net.minecraft.world.entity.player.Player player) {
        return menu.slots.stream().anyMatch(slot -> slot.container == player.getInventory() && !slot.mayPickup(player));
    }

    private static void registerSource(MenuType<?> type, String path) {
        DesktopItemSources.register(type, (player, menu) -> {
            var stack = player.getMainHandItem();
            var item = stack.getItem();
            var key = BuiltInRegistries.ITEM.getKey(item);
            // The same filter editors also open against a conduit. Such menus have no held source.
            if (stack.isEmpty() || !key.getNamespace().equals("enderio")) return null;
            boolean matches = switch (path) {
                case "chemical_filter" -> key.getPath().equals("basic_chemical_filter");
                case "redstone_count_filter" -> key.getPath().equals("redstone_counting_filter");
                case "redstone_and_filter" -> CHANNEL_ITEMS.contains(key.getPath());
                default -> key.getPath().equals(path);
            };
            if (!matches) return null;
            if (menu instanceof BaseEnderMenu && player instanceof ServerPlayer
                    && !handFilter(menu, player))
                return null;
            for (int i = 0; i < 9; i++) {
                if (player.getInventory().getItem(i) == stack)
                    return new DesktopItemSources.Source(i, key + "/" + i, stack, candidate -> candidate.is(item));
            }
            throw new IllegalStateException("Selected filter is outside the hotbar");
        });
    }

    public static boolean forward(ServerPlayer player, AbstractContainerMenu menu, ClientboundSyncSlotDataPacket update) {
        if (DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !BOUND.contains(menu.getType()) || update.containerId() != menu.containerId) return false;
        var bytes = DesktopPayloadCodecs.encode(player.registryAccess(), ClientboundSyncSlotDataPacket.STREAM_CODEC, update);
        return DesktopSessions.sendSessionPayload(player, DesktopSessions.activeNetworkSessionId(player),
                update.type().id(), bytes);
    }
}
