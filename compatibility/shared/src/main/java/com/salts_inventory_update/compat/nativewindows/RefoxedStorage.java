package com.salts_inventory_update.compat.nativewindows;

import com.google.common.base.Equivalence;
import com.salts_inventory_update.api.server.desktop.DesktopStorageAction;
import it.unimi.dsi.fastutil.ints.IntList;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntPredicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;

/** ReFoxed's own externalSlots reads player.containerMenu, which is deliberately detached in SIU. */
final class RefoxedStorage implements DesktopStorageAction {
    static final byte SORT = 0, DEPOSIT = 1, WITHDRAW = 2, DEPOSIT_ALL = 3, WITHDRAW_ALL = 4, DROP = 5;
    private final RefoxedSort playerSort;
    private final Rules rules;
    private final Comparator<ItemStack> fallback;
    private final Equivalence<ItemStack> stackable;
    private final boolean legacy;

    static final class Rules {
        private final Method lookup, disabled, range, x, y;
        private final int unset;

        Rules() throws ReflectiveOperationException {
            var config = RefoxedSort.type("config.InvTweaksConfig");
            lookup = config.getMethod("getPlayerContOverride", Player.class, String.class, String.class);
            var override = lookup.getReturnType();
            disabled = override.getMethod("isSortDisabled");
            range = override.getMethod("getSortRange");
            x = override.getMethod("getX");
            y = override.getMethod("getY");
            unset = config.getField("NO_POS_OVERRIDE").getInt(null);
        }

        Object lookup(Player player, AbstractContainerMenu menu) throws ReflectiveOperationException {
            String name = menu.getClass().getName();
            String vanilla = menu instanceof ChestMenu ? "ContainerScreen" : menu instanceof ShulkerBoxMenu ? "ShulkerBoxScreen"
                : menu instanceof DispenserMenu ? "DispenserScreen" : menu instanceof HopperMenu ? "HopperScreen"
                : menu.getClass() == CraftingMenu.class ? "CraftingScreen" : grid(menu) ? "CrafterScreen" : null;
            String screen = printer(menu) ? "dan200.computercraft.client.gui.PrinterScreen"
                : furnace(menu) ? name.replace("ironfurnaces.container.", "ironfurnaces.gui.").replace("Container", "Screen")
                : vanilla == null ? name : "net.minecraft.client.gui.screens.inventory." + vanilla;
            return lookup.invoke(null, player, screen, name);
        }

        boolean enabled(Object override) throws ReflectiveOperationException {
            return override == null || !(boolean) disabled.invoke(override);
        }

        IntList range(Object override) throws ReflectiveOperationException {
            return override == null ? null : (IntList) range.invoke(override);
        }

        boolean allowsDrop(Player owner, AbstractContainerMenu menu, int id) throws ReflectiveOperationException {
            if (printer(menu) && !paperSlot(id) || grid(menu) && !gridSlot(menu, id)
                    || furnace(menu) && !factoryInput(menu, id)) return false;
            var override = lookup(owner, menu);
            var ids = range(override);
            return enabled(override) && (ids == null || ids.contains(id));
        }

        boolean explicitPosition(Object override) throws ReflectiveOperationException {
            return override != null && (int) x.invoke(override) != unset && (int) y.invoke(override) != unset;
        }
    }

    static RefoxedStorage bind(boolean legacy, RefoxedSort playerSort) {
        try {
            return new RefoxedStorage(legacy, playerSort);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported Inventory Tweaks storage rules", failure);
        }
    }

    @SuppressWarnings("unchecked")
    private RefoxedStorage(boolean legacy, RefoxedSort playerSort) throws ReflectiveOperationException {
        this.playerSort = playerSort;
        this.legacy = legacy;
        rules = new Rules();
        var utils = RefoxedSort.type("util.Utils");
        fallback = (Comparator<ItemStack>) utils.getField("FALLBACK_COMPARATOR").get(null);
        stackable = (Equivalence<ItemStack>) utils.getField("STACKABLE").get(null);
    }

    static boolean printer(AbstractContainerMenu menu) {
        return menu.getClass().getName().equals("dan200.computercraft.shared.peripheral.printer.PrinterMenu")
            && menu.slots.size() == 49;
    }

    // Vanilla 3x3 grids have a result and 36 player slots. The preview comes
    // last in the crafter and first at a workbench. Neither is an input.
    static boolean grid(AbstractContainerMenu menu) {
        return menu.slots.size() == 46 && (menu.getClass() == CraftingMenu.class
            || menu.getClass().getName().equals("net.minecraft.world.inventory.CrafterMenu"));
    }

    private static boolean gridSlot(AbstractContainerMenu menu, int id) {
        int first = menu.getClass() == CraftingMenu.class ? 1 : 0;
        if (id < first || id >= first + 9) return false;
        var slot = menu.getSlot(id);
        return slot.mayPlace(slot.getItem());
    }

    static boolean furnace(AbstractContainerMenu menu) {
        return menu.slots.size() == 55 && menu.getClass().getName().startsWith("ironfurnaces.container.furnaces.")
            && factoryInput(menu, 9);
    }

    private static boolean factoryInput(AbstractContainerMenu menu, int id) {
        return id >= 7 && id < 13 && menu.getSlot(id).getClass().getName()
            .equals("ironfurnaces.container.slots.SlotIronFurnaceInputFactory");
    }

    // ReFoxed counts active exterior slots, including results, for its nine-slot
    // button threshold. Only the active inputs are eligible for inventory actions.
    static boolean factoryControls(AbstractContainerMenu menu, boolean positioned) {
        if (!menu.getSlot(9).isActive()) return false;
        if (positioned) return true;
        int active = 0;
        for (int id = 0; id < 19; id++) if (menu.getSlot(id).isActive() && ++active >= 9) return true;
        return false;
    }

    static boolean paperSlot(int id) { return id >= 1 && id <= 6; }

    @Override public boolean acceptsPlayerInventory() { return !legacy; }

    @Override public IntPredicate machineSlots(AbstractContainerMenu menu) {
        // Reordering the output could feed a printed page back into the input.
        // Ink, completed sheets and the player's slots are outside the paper tray.
        if (!legacy && grid(menu)) return id -> gridSlot(menu, id);
        if (furnace(menu)) return id -> factoryInput(menu, id);
        return printer(menu) ? RefoxedStorage::paperSlot : null;
    }

    private static int anchor(byte[] data) { return (data[1] & 255) << 8 | (data[2] & 255); }

    static boolean valid(byte[] data, boolean legacy, int size) {
        if (data.length == 0 || size <= 0 || size > Short.MAX_VALUE) return false;
        if (legacy) return data.length == 1 && data[0] == SORT;
        if (data[0] == DROP) return data.length == 3 && anchor(data) < size;
        if (data[0] != SORT) return data.length == 1 && data[0] >= DEPOSIT && data[0] <= WITHDRAW_ALL;
        return StorageRanks.valid(data, size);
    }

    @Override public Request resolve(ServerPlayer player, AbstractContainerMenu menu, byte[] data) {
        if (player.isCreative() || player.isSpectator() || !valid(data, legacy, menu.slots.size())) return null;
        try {
            if (menu == player.inventoryMenu) {
                if (data[0] != DROP || anchor(data) < 9 || anchor(data) > 44) return null;
                var locked = playerSort.lockedSlots(player);
                // ReFoxed always throws the explicitly selected stack. Its inventory rules
                // protect other stacks, while Core enforces source locks even on the anchor.
                int selected = menu.getSlot(anchor(data)).getContainerSlot();
                return new DropFromSlot(anchor(data), List.of(), index -> index == selected || !locked.contains(index));
            }
            Object override = rules.lookup(player, menu);
            if (!rules.enabled(override)) return null;
            if (data[0] != DROP && (grid(menu)
                    || furnace(menu) && !factoryControls(menu, rules.explicitPosition(override)))) return null;
            var range = rules.range(override);
            if (data[0] == DROP) return new DropFromSlot(anchor(data), range, index -> false);
            if (data[0] != SORT) {
                var locked = playerSort.lockedSlots(player);
                return new Transfer(range, index -> !locked.contains(index),
                    data[0] == DEPOSIT || data[0] == DEPOSIT_ALL, data[0] == DEPOSIT || data[0] == WITHDRAW, false);
            }
            if (legacy) return new Sort(range, fallback);
            return new Sort(range, StorageRanks.decode(data, menu, stackable, fallback));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Inventory Tweaks storage request", failure);
        }
    }
}
