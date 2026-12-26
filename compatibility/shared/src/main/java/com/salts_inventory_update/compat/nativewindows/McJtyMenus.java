package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import java.util.function.BiConsumer;
import net.minecraft.world.inventory.MenuType;

/** Machines send a position. Direct editors use the ordinary menu factory.
 * Linked tablets send their remote dimension, position and machine state but
 * the session belongs to the held tablet, even across dimensions. */
public final class McJtyMenus {
    private static final RegistrationSet<MenuType<?>> MACHINES = RegistrationSet.identity();
    private static final RegistrationSet<MenuType<?>> EDITORS = RegistrationSet.identity();
    private static final Set<String> REMOTE = Set.of("storage_scanner_remote", "screen_remote", "screen_remote_creative");
    private static final Set<String> PORTABLE = Set.of("crafting_card", "filter_module", "tablet", "redstone_information");
    private static final List<Family> FAMILIES = List.of(
            new Family("rftoolsbase", "machine_infuser", "crafting_card", "filter_module", "tablet"),
            new Family("rftoolspower", "coalgenerator", "blazing_generator", "blazing_agitator",
                    "blazing_infuser", "dimensionalcell", "ender_monitor", "endergenic",
                    "pearl_injector", "power_monitor"),
            new Family("rftoolsstorage", "modular_storage", "storage_scanner", "storage_scanner_remote", "crafting_manager"),
            new Family("rftoolsbuilder", "builder", "composer", "scanner", "projector", "mover",
                    "mover_controller", "vehicle_builder", "shield"),
            new Family("rftoolsutility", "crafter", "tank", "analog", "counter", "timer", "invchecker",
                    "logic", "redstone_receiver", "redstone_transmitter", "sensor", "sequencer",
                    "environmental_controller", "matter_beamer", "spawner", "matter_receiver",
                    "matter_transmitter", "dialing_device", "screen_controller", "screen",
                    "screen_remote", "screen_remote_creative", "redstone_information"),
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
            boolean direct = PORTABLE.contains(name);
            var types = direct || REMOTE.contains(name) ? EDITORS : MACHINES;
            if (type == null || !types.add(type)) return;
            DesktopMenuBindings.register(type, Owners.INSTANCE, !direct, null, null, Owners.INSTANCE);
            // The native sort widgets know which displayed cells are real.
            // Never permute recipe templates, modules, filters or upgrades.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            if (mod.equals("rftoolsstorage") && !McJtyGrid.handler(name).isEmpty()) McJtyGrid.bind(type);
        }));
    }

    public static boolean registered(MenuType<?> type) {
        return MACHINES.contains(type) || EDITORS.contains(type);
    }

    public static boolean placed(MenuType<?> type) { return MACHINES.contains(type); }

    public static ItemStack source(MenuType<?> type, Player player) {
        if (!EDITORS.contains(type)) return ItemStack.EMPTY;
        var menu = BuiltInRegistries.MENU.getKey(type);
        var first = player.getUsedItemHand() == InteractionHand.OFF_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        var stack = player.getItemInHand(first);
        if (opens(menu.getPath(), BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())) return stack;
        var other = first == InteractionHand.MAIN_HAND ? player.getOffhandItem() : player.getMainHandItem();
        return opens(menu.getPath(), BuiltInRegistries.ITEM.getKey(other.getItem()).toString()) ? other : ItemStack.EMPTY;
    }

    static boolean opens(String editor, String item) {
        // A tablet changes item ID with the active card. Sneaking always
        // opens the tablet's card inventory, including a linked tablet.
        return switch (editor) {
            case "storage_scanner_remote" -> item.equals("rftoolsstorage:tablet_scanner");
            case "screen_remote", "screen_remote_creative" -> item.equals("rftoolsutility:tablet_screen");
            case "redstone_information" -> item.equals("rftoolsutility:redstone_information")
                    || item.equals("rftoolsutility:tablet_redstone");
            case "tablet" -> item.equals("rftoolsbase:tablet") || item.equals("rftoolsbase:tablet_filled")
                    || item.equals("rftoolsstorage:tablet_scanner") || item.equals("rftoolsutility:tablet_screen")
                    || item.equals("rftoolsutility:tablet_redstone");
            case "crafting_card", "filter_module" -> item.equals("rftoolsbase:" + editor);
            default -> false;
        };
    }

    /** The editor is a separate screen while the Builder or Composer stays
     * detached. Its packets only carry a position, never a session id. */
    public interface ShapeOwner extends PlayerSlots, DesktopNativeBlockSource {
        boolean siu$editingShape();
        void siu$editingShape(boolean active);
    }

    public interface NativeShape {
        boolean siu$nativeShape(AbstractContainerMenu owner, ShapeStep step);
    }

    private static boolean shapeOwner(ServerPlayer player, AbstractContainerMenu menu, BlockPos position) {
        return menu instanceof ShapeOwner owner && owner.siu$inventory() == player.getInventory()
                && (menu.getType() == NativeMenuSupport.type("rftoolsbuilder:builder")
                    || menu.getType() == NativeMenuSupport.type("rftoolsbuilder:composer"))
                && position.equals(owner.desktopSourcePosition());
    }

    public static boolean openShape(ServerPlayer player, BlockPos position, Runnable close) {
        if (!DesktopSessions.shouldCapture(player)) {
            close.run();
            return true;
        }
        var current = player.containerMenu;
        if (current == player.inventoryMenu)
            return shapeStep(player, position, ShapeStep.ENTER, () -> {
                // Supersede an interrupted fallback before the next edit.
                if (player.level().getBlockEntity(position) instanceof NativeShape tile)
                    tile.siu$nativeShape(player.inventoryMenu, ShapeStep.RETURN);
            });
        if (!shapeOwner(player, current, position) || !current.stillValid(player)) return false;
        var source = player.level().getBlockEntity(position);
        if (!(source instanceof NativeShape tile) || source.isRemoved()) return false;
        close.run();
        return tile.siu$nativeShape(player.inventoryMenu, ShapeStep.ENTER);
    }

    public enum ShapeStep { ENTER, EDIT, RETURN }

    public static boolean shapeStep(ServerPlayer player, BlockPos position, ShapeStep step, Runnable action) {
        if (player.containerMenu != player.inventoryMenu) return false;
        if (step != ShapeStep.ENTER && player.level().isLoaded(position)
                && player.level().getBlockEntity(position) instanceof NativeShape tile
                && tile.siu$nativeShape(player.inventoryMenu, step)) {
            action.run();
            return true;
        }
        var match = new AbstractContainerMenu[1];
        if (!DesktopSessions.hasOpenSessionMatching(player, menu -> {
            if (!shapeOwner(player, menu, position)
                    || ((ShapeOwner) menu).siu$editingShape() != (step != ShapeStep.ENTER)) return false;
            match[0] = menu;
            return true;
        })) return false;

        // Recheck access and the original block entity (including dimension
        // and replacement at the same coordinates) before accepting the packet.
        var menu = match[0];
        boolean[] accepted = {false};
        DesktopSessions.withSessionTransition(player, menu.containerId, () -> {
            if (player.containerMenu != menu) return;
            ((ShapeOwner) menu).siu$editingShape(step != ShapeStep.RETURN);
            accepted[0] = true;
            action.run();
        });
        return accepted[0];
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
