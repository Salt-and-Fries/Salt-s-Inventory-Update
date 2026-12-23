package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import java.util.function.BiConsumer;
import net.minecraft.world.inventory.MenuType;

/** Block menus serialize a position. Direct item editors use the live stack
 * in the opening hand and the publisher's ordinary menu factory. */
public final class McJtyMenus {
    private static final RegistrationSet<MenuType<?>> MACHINES = RegistrationSet.identity();
    private static final RegistrationSet<MenuType<?>> EDITORS = RegistrationSet.identity();
    private static final Set<String> PORTABLE = Set.of("crafting_card", "filter_module", "tablet", "redstone_information");
    private static final List<Family> FAMILIES = List.of(
            new Family("rftoolsbase", "machine_infuser", "crafting_card", "filter_module", "tablet"),
            new Family("rftoolspower", "coalgenerator", "blazing_generator", "blazing_agitator",
                    "blazing_infuser", "dimensionalcell", "ender_monitor", "endergenic",
                    "pearl_injector", "power_monitor"),
            new Family("rftoolsstorage", "modular_storage", "storage_scanner", "crafting_manager"),
            new Family("rftoolsbuilder", "builder", "composer", "scanner", "projector", "mover",
                    "mover_controller", "vehicle_builder", "shield"),
            new Family("rftoolsutility", "crafter", "tank", "analog", "counter", "timer", "invchecker",
                    "logic", "redstone_receiver", "redstone_transmitter", "sensor", "sequencer",
                    "environmental_controller", "matter_beamer", "spawner", "matter_receiver",
                    "matter_transmitter", "dialing_device", "screen_controller", "screen", "redstone_information"),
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
            boolean editor = PORTABLE.contains(name);
            if (type == null || !(editor ? EDITORS : MACHINES).add(type)) return;
            DesktopMenuBindings.register(type, Owners.INSTANCE, !editor, null, null, Owners.INSTANCE);
            // The native sort widgets know which displayed cells are real.
            // Never permute recipe templates, modules, filters or upgrades.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        }));
    }

    public static boolean placed(MenuType<?> type) { return MACHINES.contains(type); }

    public static ItemStack source(MenuType<?> type, Player player) {
        if (!EDITORS.contains(type)) return ItemStack.EMPTY;
        var menu = BuiltInRegistries.MENU.getKey(type);
        var hand = "redstone_information".equals(menu.getPath()) && player.getUsedItemHand() == InteractionHand.OFF_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        var stack = player.getItemInHand(hand);
        var item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (menu.equals(item)) return stack;
        // A filled tablet opens its own editor on sneak-use or the active card on use.
        return "rftoolsbase:tablet_filled".equals(item.toString())
                && ("tablet".equals(menu.getPath()) || "redstone_information".equals(menu.getPath()))
                ? stack : ItemStack.EMPTY;
    }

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
