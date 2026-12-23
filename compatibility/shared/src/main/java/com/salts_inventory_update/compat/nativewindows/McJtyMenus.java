package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import java.util.function.BiConsumer;
import net.minecraft.world.inventory.MenuType;

/** Placed machines only. The scanner tablet and other portable owners do not
 * share the validity or inventory contract of a block at the current position. */
public final class McJtyMenus {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final List<Family> FAMILIES = List.of(
            new Family("rftoolsbase", "machine_infuser"),
            new Family("rftoolspower", "coalgenerator", "blazing_generator", "blazing_agitator",
                    "blazing_infuser", "dimensionalcell", "ender_monitor", "endergenic",
                    "pearl_injector", "power_monitor"),
            new Family("rftoolsstorage", "modular_storage", "storage_scanner", "crafting_manager"),
            new Family("rftoolsbuilder", "builder", "composer", "scanner", "projector", "mover",
                    "mover_controller", "vehicle_builder", "shield"),
            new Family("rftoolsutility", "crafter", "tank", "analog", "counter", "timer", "invchecker",
                    "logic", "redstone_receiver", "redstone_transmitter", "sensor", "sequencer",
                    "environmental_controller", "matter_beamer", "spawner", "matter_receiver",
                    "matter_transmitter", "dialing_device", "screen_controller", "screen"),
            new Family("xnet", "controller", "router", "wireless_router", "connector"));

    private record Family(String mod, String... menus) {}

    private McJtyMenus() {}

    static void forInstalled(BiConsumer<String, String> register) {
        for (var family : FAMILIES) {
            if (!DesktopEnvironment.isModLoaded(family.mod)) continue;
            for (String menu : family.menus) register.accept(family.mod, menu);
        }
    }

    static void initializeCommon() {
        if (DesktopEnvironment.isModLoaded("mcjtylib"))
            DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        forInstalled((mod, name) -> CompatibilityRegistrations.register(mod, () -> {
            var type = NativeMenuSupport.type(mod + ":" + name);
            if (type == null || !BOUND.add(type)) return;
            DesktopMenuBindings.register(type, Owners.INSTANCE, true, null, null, Owners.INSTANCE);
            // The native sort widgets know which displayed cells are real.
            // Never permute recipe templates, modules, filters or upgrades.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        }));
    }

    public static boolean hosted(MenuType<?> type) { return BOUND.contains(type); }

    /** McJtyLib wraps the player's inventory in the same slot class used by machines. */
    public interface PlayerSlots {
        Inventory siu$inventory();
        int siu$playerIndex(Slot slot);
    }

    private enum Owners implements DesktopMenuBindings.SlotAccess, DesktopMenuBindings.GesturePolicy {
        INSTANCE;

        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

        @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory inventory) {
            return slot.container == inventory || menu instanceof PlayerSlots owner
                    && owner.siu$inventory() == inventory && owner.siu$playerIndex(slot) >= 0;
        }

        @Override public Object physicalOwner(AbstractContainerMenu menu, Slot slot) {
            if (menu instanceof PlayerSlots owner && owner.siu$playerIndex(slot) >= 0)
                return owner.siu$inventory();
            return slot.container;
        }

        @Override public int physicalIndex(AbstractContainerMenu menu, Slot slot) {
            int index = menu instanceof PlayerSlots owner ? owner.siu$playerIndex(slot) : -1;
            return index < 0 ? slot.getContainerSlot() : index;
        }

        @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
        @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) { return false; }
    }
}
