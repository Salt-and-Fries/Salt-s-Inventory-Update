package com.salts_inventory_update.compat.nativewindows;

import com.google.common.base.Equivalence;
import com.salts_inventory_update.api.server.desktop.DesktopStorageAction;
import it.unimi.dsi.fastutil.ints.IntList;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** ReFoxed's own externalSlots reads player.containerMenu, which is deliberately detached in SIU. */
final class RefoxedStorage implements DesktopStorageAction {
    static final byte SORT = 0, DEPOSIT = 1, WITHDRAW = 2, DEPOSIT_ALL = 3, WITHDRAW_ALL = 4;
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
                : menu instanceof DispenserMenu ? "DispenserScreen" : menu instanceof HopperMenu ? "HopperScreen" : null;
            String screen = vanilla == null ? name : "net.minecraft.client.gui.screens.inventory." + vanilla;
            return lookup.invoke(null, player, screen, name);
        }

        boolean enabled(Object override) throws ReflectiveOperationException {
            return override == null || !(boolean) disabled.invoke(override);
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

    // Transmit only the preferred order, never stacks. Both sides index the real menu slot list.
    static byte[] order(AbstractContainerMenu menu, Comparator<ItemStack> comparator) {
        int size = menu.slots.size();
        ByteBuffer buffer = ByteBuffer.allocate(1 + size * 2);
        buffer.put(SORT);
        var sorted = menu.slots.stream().filter(slot -> slot.hasItem())
            .sorted(Comparator.comparing(Slot::getItem, comparator)).toList();
        for (int i = 0; i < size; i++) buffer.putShort((short) -1);
        for (int rank = 0; rank < sorted.size(); rank++) {
            int index = sorted.get(rank).index;
            if (index >= 0 && index < size) buffer.putShort(1 + 2 * index, (short) rank);
        }
        return buffer.array();
    }

    static boolean valid(byte[] data, boolean legacy, int size) {
        if (data.length == 0 || size <= 0 || size > Short.MAX_VALUE) return false;
        if (legacy) return data.length == 1 && data[0] == SORT;
        if (data[0] != SORT) return data.length == 1 && data[0] >= DEPOSIT && data[0] <= WITHDRAW_ALL;
        if (data.length != 1 + size * 2) return false;
        ByteBuffer buffer = ByteBuffer.wrap(data, 1, size * 2);
        while (buffer.hasRemaining()) {
            short rank = buffer.getShort();
            if (rank < -1 || rank >= size) return false;
        }
        return true;
    }

    @Override public Request resolve(ServerPlayer player, AbstractContainerMenu menu, byte[] data) {
        if (player.isCreative() || player.isSpectator() || !valid(data, legacy, menu.slots.size())) return null;
        try {
            Object override = rules.lookup(player, menu);
            if (!rules.enabled(override)) return null;
            List<Integer> range = override == null ? null : (IntList) rules.range.invoke(override);
            if (data[0] != SORT) {
                var locked = playerSort.lockedSlots(player);
                return new Transfer(range, index -> !locked.contains(index),
                    data[0] == DEPOSIT || data[0] == DEPOSIT_ALL, data[0] == DEPOSIT || data[0] == WITHDRAW, false);
            }
            if (legacy) return new Sort(range, fallback);
            ByteBuffer buffer = ByteBuffer.wrap(data, 1, data.length - 1);
            Map<Equivalence.Wrapper<ItemStack>, Integer> ranks = new HashMap<>();
            for (var slot : menu.slots) {
                short rank = buffer.getShort();
                if (rank >= 0 && slot.hasItem()) ranks.merge(stackable.wrap(slot.getItem().copy()), (int) rank, Math::min);
            }
            return new Sort(range, Comparator.comparingInt((ItemStack stack) ->
                ranks.getOrDefault(stackable.wrap(stack), Integer.MAX_VALUE)).thenComparing(fallback));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Inventory Tweaks storage request", failure);
        }
    }
}
