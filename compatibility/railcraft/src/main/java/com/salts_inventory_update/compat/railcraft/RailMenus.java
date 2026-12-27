package com.salts_inventory_update.compat.railcraft;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import mods.railcraft.world.inventory.RailcraftMenu;
import mods.railcraft.world.inventory.slot.RailcraftSlot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** One publisher menu hierarchy. Blocks and carts carry different opening
 * data, but their own factories read it and enforce different validity rules. */
public final class RailMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "railcraft";
    static final List<String> MENUS = List.of(
            "manual_rolling_machine", "powered_rolling_machine", "feed_station", "cart_dispenser", "train_dispenser",
            "item_manipulator", "fluid_manipulator", "switch_track_routing", "dumping_track", "routing_track",
            "item_detector", "tank_detector", "advanced_detector", "sheep_detector", "locomotive_detector", "routing_detector",
            "hobbyist_steam_engine", "steam_engine", "energy_minecart", "tank_minecart", "cargo_minecart",
            "track_layer", "track_relayer", "track_undercutter", "tunnel_bore", "creative_locomotive",
            "electric_locomotive", "steam_locomotive", "diesel_locomotive", "blast_furnace", "coke_oven", "steam_oven",
            "steam_turbine", "crusher", "tank", "water_tank_siding", "solid_fueled_steam_boiler", "fluid_fueled_steam_boiler");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private RailMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            // The Void Chest uses generic_9x3 and deletes its contents every eight ticks.
            NativeMenuSupport.excludeChestStorage(MOD + ":void_chest");
            for (String name : MENUS) {
                var type = NativeMenuSupport.type(MOD + ":" + name);
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, true, new DesktopMenuBindings.SlotAccess() {
                    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

                    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                        return slot instanceof RailcraftSlot rail && rail.isPhantom();
                    }
                }, null);
                DesktopServerApi.registerWindow(type, new RailMenus());
                RailFilterWire.bind(type);
            }
        });
    }

    // The publisher supports ghost targets on any of its menus with an
    // active phantom slot. Never redirect a sample to the player's inventory.
    static void sample(DesktopServerPayloadContext<AbstractContainerMenu> context, int index, ItemStack sample) {
        var menu = context.menu();
        if (!context.visible() || context.player().isSpectator() || !menu.stillValid(context.player())
                || !context.carriedStack().isEmpty() || index < 0 || index >= menu.slots.size()
                || !(menu.getSlot(index) instanceof RailcraftSlot slot) || !slot.isPhantom() || !slot.isActive()
                || sample.isEmpty() || sample.getCount() > sample.getMaxStackSize() || !slot.mayPlace(sample)) {
            context.reject("Invalid Railcraft filter target");
            return;
        }
        slot.set(sample);
        context.broadcastChanges();
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof RailcraftMenu;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
}
