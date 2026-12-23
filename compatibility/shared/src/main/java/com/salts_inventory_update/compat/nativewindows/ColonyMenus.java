package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Physical MineColonies storage and the independently usable Architect's Cutter. */
final class ColonyMenus {
    static final String COLONY = "minecolonies", DOMUM = "domum_ornamentum";
    static final String RACK = COLONY + ":rack_inv", GRAVE = COLONY + ":grave_inv";
    static final String BUILDING = COLONY + ":building_inv", CITIZEN = COLONY + ":citizen_inv";
    static final String CRAFT = COLONY + ":crafting_building", FURNACE = COLONY + ":crafting_furnace";
    static final String BREW = COLONY + ":crafting_brewingstand";
    static final String CUTTER = DOMUM + ":architects_cutter";
    static final String CONTAINER = "com.minecolonies.api.inventory.container.Container";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ColonyMenus() {}

    static void initialize(ColonyLessons.Decoder reader) {
        if (DesktopEnvironment.isModLoaded(COLONY) || DesktopEnvironment.isModLoaded(DOMUM))
            DesktopEnvironment.onServerStarting(server -> install(reader));
    }

    static void install(ColonyLessons.Decoder reader) {
        CompatibilityRegistrations.register(COLONY, () -> {
            storage(RACK, "Rack");
            storage(GRAVE, "Grave");
            storage(BUILDING, "BuildingInventory");
            storage(CITIZEN, "CitizenInventory");
            lesson(CRAFT, "Crafting", reader);
            lesson(FURNACE, "CraftingFurnace", reader);
            lesson(BREW, "CraftingBrewingstand", reader);
        });
        CompatibilityRegistrations.register(DOMUM, () -> {
            var type = NativeMenuSupport.type(CUTTER);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.bindNative(type, false);
            DesktopServerApi.registerWindow(type, new Owner("com.ldtteam.domumornamentum.container.ArchitectsCutterContainer"));
            // Dynamic component inputs and a recipe result are not a sortable inventory.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        });
    }

    private static void lesson(String name, String kind, ColonyLessons.Decoder reader) {
        var type = NativeMenuSupport.type(name);
        if (type == null || !BOUND.add(type)) return;
        // The building learns a recipe. Every non-player slot is a sample or
        // a preview, including the result. No sample can become a real stack.
        NativeMenuSupport.bindNative(type, true, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return slot.index < menu.slots.size() - 36;
            }
        }, null);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, new Owner(CONTAINER + kind));
        ColonyLessons.bind(type, kind, reader);
    }

    private static void storage(String name, String kind) {
        var type = NativeMenuSupport.type(name);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, true);
        DesktopServerApi.registerWindow(type, new Owner(CONTAINER + kind));
        // A citizen has four equipment cells between storage and the player's inventory.
        int fixed = name.equals(CITIZEN) ? 40 : 36;
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index < menu.slots.size() - fixed);
    }

    // MineColonies creates client menus from the original station positions.
    // A standard MenuType.create(id, inventory) loses that buffer on both loaders.
    private record Owner(String className) implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
        @Override public boolean usesNativeOpening() { return true; }
        @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
        @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
            return menu.getClass().getName().equals(className);
        }
    }
}
