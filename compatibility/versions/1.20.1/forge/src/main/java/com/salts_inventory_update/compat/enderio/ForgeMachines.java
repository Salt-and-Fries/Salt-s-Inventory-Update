package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Inventory;

/** The 6.x line synchronizes machine settings on the block entity without EnderCore's slot packets. */
public final class ForgeMachines {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final List<String> STATIONS = List.of(
            "alloy_smelter", "primitive_alloy_smelter", "sag_mill", "stirling_generator", "wired_charger",
            "fluid_tank", "painting_machine", "slice_n_splice", "soul_binder", "soul_engine", "crafter",
            "powered_spawner", "enchanter", "impulse_hopper", "vacuum_chest", "xp_vacuum", "capacitor_bank",
            "drain", "aversion_obelisk", "xp_obelisk", "travel_anchor");

    static final Set<String> FILTERS = Set.of("item_filter", "fluid_filter", "entity_filter",
            "redstone_count_filter", "redstone_timer_filter", "redstone_and_filter");

    private ForgeMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("enderio", ForgeMachines::bind));
    }

    static Set<MenuType<?>> bind() {
        Set<MenuType<?>> types = new HashSet<>();
        for (String path : STATIONS) {
            var type = NativeMenuSupport.type("enderio:" + path);
            if (type == null) continue;
            types.add(type);
            if (!BOUND.add(type)) continue;
            NativeMenuSupport.bindNative(type, true);
            bindTransfers(type);
        }
        for (var path : FILTERS) {
            var type = NativeMenuSupport.type("enderio:" + path);
            if (type == null) continue;
            types.add(type);
            if (!BOUND.add(type)) continue;
            // The publisher reads the selected stack on both sides. Sample cells
            // share an empty backing container and must never take real items.
            NativeMenuSupport.bindNative(type, false, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                    return !(slot.container instanceof Inventory);
                }
            }, null);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopItemSources.register(type, (player, menu) -> {
                var held = player.getMainHandItem();
                var item = held.getItem();
                int index = player.getInventory().selected;
                return new DesktopItemSources.Source(index, "enderio:" + path + "/" + index,
                        held, candidate -> candidate.is(item));
            });
            bindTransfers(type);
        }
        var conduit = NativeMenuSupport.type("enderio:conduit");
        if (conduit != null) {
            types.add(conduit);
            if (BOUND.add(conduit)) {
                ForgeConduit.bind(conduit);
                bindTransfers(conduit);
            }
        }
        var coordinate = NativeMenuSupport.type(ForgeCoordinates.MENU);
        if (coordinate != null) {
            types.add(coordinate);
            if (BOUND.add(coordinate)) ForgeCoordinates.bind(coordinate);
        }
        return types;
    }

    private static void bindTransfers(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
                return true;
            }
        });
    }
}
