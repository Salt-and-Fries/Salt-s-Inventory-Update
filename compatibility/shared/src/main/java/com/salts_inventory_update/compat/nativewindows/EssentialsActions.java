package com.salts_inventory_update.compat.nativewindows;

import com.google.common.base.Equivalence;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopStorageAction;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Inventory Essentials normally targets player.containerMenu. Resolve the authenticated desktop menu instead. */
final class EssentialsActions implements DesktopStorageAction {
    static final byte SORT = 0, SINGLE = 1, TYPE = 2, EACH = 3, ALL = 4,
        RESTOCK = 5, REFILL = 6, DUMP = 7, CONSOLIDATE = 8, DROP = 9, DRAG = 10, OUTSIDE = 11;
    static final byte DEPOSIT = 1, WITHDRAW = 2, HOTBAR = 3, INTERNAL = 4;
    private static final Comparator<ItemStack> STABLE = (a, b) -> 0;
    private final Method active, sameInventory, armorSet;
    private final Map<Byte, Field> options = new HashMap<>();
    private final Field allowEmpty, armor;
    private final boolean restock, dump;
    private final Set<?> ignoredSlots, ignoredMenus, ignoredTypes;
    private final Predicate<ItemStack> protectedItem;
    final Equivalence<ItemStack> items;

    static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName("net.blay09.mods.inventoryessentials." + name, false, EssentialsActions.class.getClassLoader());
    }

    static EssentialsActions bind(BiPredicate<ItemStack, ItemStack> matches) {
        return bind(matches, stack -> false);
    }

    static EssentialsActions bind(BiPredicate<ItemStack, ItemStack> matches, Predicate<ItemStack> protectedItem) {
        try {
            return new EssentialsActions(matches, protectedItem);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported Inventory Essentials controls", failure);
        }
    }

    private EssentialsActions(BiPredicate<ItemStack, ItemStack> matches, Predicate<ItemStack> protectedItem)
            throws ReflectiveOperationException {
        this.protectedItem = protectedItem;
        active = type("InventoryEssentialsConfig").getMethod("getActive");
        var config = active.getReturnType();
        options.put(SINGLE, config.getField("enableSingleTransfer"));
        options.put(TYPE, config.getField("enableBulkTransfer"));
        options.put(EACH, config.getField("enableBulkTransferSingle"));
        options.put(ALL, config.getField("enableBulkTransferAll"));
        options.put(DROP, config.getField("enableBulkDrop"));
        options.put(DRAG, config.getField("enableShiftDrag"));
        options.put(OUTSIDE, options.get(DROP));
        // 8.x ships neither operation. The dedicated server has no client
        // key bindings, so use the publisher's common packet types instead.
        restock = provides("network.RestockInventoryMessage");
        dump = provides("network.DumpToContainerMessage");
        armor = config.getField("bulkTransferArmorSets");
        armorSet = type("InventoryUtils").getMethod("findMatchingArmorSetSlots", AbstractContainerMenu.class, Slot.class);
        for (var field : config.getFields()) if (field.getName().equals("enableMiddleClickSort")) options.put(SORT, field);
        allowEmpty = config.getField("allowBulkTransferAllOnEmptySlot");
        sameInventory = type("InventoryUtils").getMethod("isSameInventory", Slot.class, Slot.class, boolean.class);
        ignoredSlots = ignored("ignored");
        ignoredMenus = ignored("ignoredMenuClasses");
        ignoredTypes = ignored("ignoredMenuTypes");
        items = new Equivalence<>() {
            @Override protected boolean doEquivalent(ItemStack a, ItemStack b) { return matches.test(a, b); }
            @Override protected int doHash(ItemStack stack) { return stack.getItem().hashCode(); }
        };
    }

    private static Set<?> ignored(String field) throws ReflectiveOperationException {
        var value = type("InventoryEssentialsIgnores").getDeclaredField(field);
        value.setAccessible(true);
        return (Set<?>) value.get(null);
    }

    private static boolean provides(String operation) {
        try {
            type(operation);
            return true;
        } catch (ClassNotFoundException absent) {
            return false;
        }
    }

    boolean enabled(byte operation) throws ReflectiveOperationException {
        if (operation == RESTOCK || operation == REFILL) return restock;
        if (operation == DUMP) return dump;
        var field = options.get(operation);
        return field == null || field.getBoolean(active.invoke(null));
    }

    boolean accepts(AbstractContainerMenu menu) {
        return !ignoredMenus.contains(menu.getClass().getName()) && (menu instanceof InventoryMenu
            || !ignoredTypes.contains(BuiltInRegistries.MENU.getKey(menu.getType())));
    }

    boolean eligible(Slot slot) {
        return slot != null && !ignoredSlots.contains(slot.getClass().getName()) && !protectedItem.test(slot.getItem());
    }

    boolean related(Slot a, Slot b, boolean separateHotbar) {
        try {
            return (boolean) sameInventory.invoke(null, a, b, separateHotbar);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Inventory Essentials inventory groups", failure);
        }
    }

    boolean allowAnchor(byte op, Slot slot) throws ReflectiveOperationException {
        return slot.hasItem() || op == SORT || (op == EACH || op == ALL) && allowEmpty.getBoolean(active.invoke(null));
    }

    @Override public boolean acceptsPlayerInventory() { return true; }
    @Override public boolean acceptsCarried() { return true; }

    static boolean armorRequest(byte[] data) {
        return data.length == 2 && (data[0] == EACH || data[0] == ALL) && data[1] >= 5 && data[1] <= 44;
    }

    private boolean available(ServerPlayer player, Slot slot) {
        return eligible(slot) && slot.container == player.getInventory() && slot.isActive()
            && (!slot.hasItem() || slot.mayPickup(player)) && !DesktopItemSources.isSlotLocked(player, slot);
    }

    private Slot emptyInventorySlot(ServerPlayer player, ItemStack item) {
        for (int index = 9; index <= 44; index++) {
            var slot = player.inventoryMenu.getSlot(index);
            if (!slot.hasItem() && available(player, slot) && slot.mayPlace(item)) return slot;
        }
        return null;
    }

    // Use the upstream armor family matcher. Exchange only real, unlocked player-menu
    // slots. This leaves the shared carried stack untouched even when one piece cannot move.
    void equip(ServerPlayer player, byte[] data, BiConsumer<Slot, ItemStack> write) {
        var menu = player.inventoryMenu;
        if (!armorRequest(data) || player.isCreative() || player.isSpectator() || player.containerMenu != menu
                || !menu.getCarried().isEmpty() || !accepts(menu)) return;
        var anchor = menu.getSlot(data[1]);
        if (!available(player, anchor) || !anchor.hasItem()) return;
        try {
            if (!enabled(data[0]) || !armor.getBoolean(active.invoke(null))) return;
            var matches = (Map<?, ?>) armorSet.invoke(null, menu, anchor);
            var pieces = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
            if (pieces.stream().noneMatch(piece -> matches.get(piece) == anchor)) return;
            boolean remove = data[1] < 9;
            for (int i = 0; i < pieces.size(); i++) {
                var gear = menu.getSlot(5 + i);
                if (!available(player, gear) || remove && !gear.hasItem()) continue;
                var slot = remove ? emptyInventorySlot(player, gear.getItem()) : (Slot) matches.get(pieces.get(i));
                if (slot == null || slot.index < 9 || slot.index > 44 || menu.getSlot(slot.index) != slot
                        || !available(player, slot) || !remove && (!slot.hasItem() || slot.getItem().getCount() != 1
                            || !gear.mayPlace(slot.getItem())) || gear.hasItem() && !slot.mayPlace(gear.getItem())) continue;
                var equipped = gear.getItem().copy();
                var candidate = slot.getItem().copy();
                write.accept(slot, equipped);
                write.accept(gear, candidate);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Inventory Essentials armor set", failure);
        }
    }

    static boolean valid(byte[] data, int size, boolean internal) {
        if (data.length == 0 || size <= 0) return false;
        return switch (data[0]) {
            case SORT -> StorageRanks.valid(data, size);
            case CONSOLIDATE -> data.length == 1;
            case OUTSIDE -> data.length == 2 && data[1] == (internal ? INTERNAL : WITHDRAW);
            case RESTOCK, REFILL, DUMP -> !internal && data.length == 1;
            case SINGLE, TYPE, EACH, ALL -> data.length == 4 && (internal
                ? data[1] == INTERNAL : data[1] >= DEPOSIT && data[1] <= HOTBAR);
            default -> false;
        };
    }

    @Override public Request resolve(ServerPlayer player, AbstractContainerMenu menu, byte[] data) {
        boolean internal = menu == player.inventoryMenu;
        if (player.isCreative() || player.isSpectator() || !accepts(menu)
                || !valid(data, menu.slots.size(), internal)) return null;
        try {
            byte op = data[0];
            if (!enabled(op == CONSOLIDATE ? SORT : op)) return null;
            if (op == OUTSIDE) return new DropMatching(internal ? List.of() :
                ids(menu.slots, slot -> !(slot.container instanceof Inventory) && eligible(slot)),
                index -> eligible(player.inventoryMenu.getSlot(index < 9 ? index + 36 : index)));
            if (!player.inventoryMenu.getCarried().isEmpty()) return null;
            var storage = menu.slots.stream().filter(slot -> eligible(slot) && (internal
                ? slot.container == player.getInventory() && slot.getContainerSlot() >= 9 && slot.getContainerSlot() < 36
                : !(slot.container instanceof Inventory))).toList();
            if (op == CONSOLIDATE) return consolidate(storage, player);
            if (op == SORT) return new Sort(ids(storage, slot -> true), StorageRanks.decode(data, menu, items, STABLE));
            if (op == RESTOCK || op == REFILL || op == DUMP) {
                boolean withdraw = op == REFILL;
                return new Transfer(ids(storage, slot -> op != RESTOCK || slot.hasItem()),
                    index -> withdraw ? !player.getInventory().getItem(index).isEmpty() : index >= 9,
                    !withdraw, true, false);
            }
            int id = (Byte.toUnsignedInt(data[2]) << 8) | Byte.toUnsignedInt(data[3]);
            var source = internal || data[1] == DEPOSIT ? player.inventoryMenu : menu;
            if (id >= source.slots.size()) return null;
            var anchor = source.slots.get(id);
            if (!eligible(anchor) || !anchor.isActive() || !anchor.mayPickup(player)
                    || DesktopItemSources.isSlotLocked(player, anchor) || !allowAnchor(op, anchor)) return null;
            if (source == player.inventoryMenu) {
                if (anchor.container != player.getInventory() || anchor.getContainerSlot() < 0 || anchor.getContainerSlot() >= 36) return null;
            } else if (!storage.contains(anchor)) return null;
            boolean toStorage = internal ? anchor.getContainerSlot() < 9 : data[1] == DEPOSIT;
            boolean one = op == SINGLE || op == EACH;
            boolean bulk = op == EACH || op == ALL;
            var reference = normalized(anchor.getItem());
            Predicate<Slot> selected = slot -> switch (op) {
                case SINGLE -> slot == anchor;
                case TYPE -> related(anchor, slot, internal) && items.equivalent(reference, normalized(slot.getItem()));
                default -> related(anchor, slot, true);
            };
            IntPredicate inventory = index -> {
                if (toStorage) return selected.test(player.inventoryMenu.getSlot(index < 9 ? index + 36 : index));
                if (data[1] == HOTBAR) return index < 9;
                return internal || !bulk || index >= 9 || !player.getInventory().getItem(index).isEmpty();
            };
            return new Transfer(ids(storage, slot -> toStorage || selected.test(slot)), inventory, toStorage, false, one);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read active Inventory Essentials settings", failure);
        }
    }

    private static List<Integer> ids(List<Slot> slots, Predicate<Slot> select) {
        return slots.stream().filter(select).map(slot -> slot.index).toList();
    }

    private static ItemStack normalized(ItemStack stack) {
        if (!stack.isDamageableItem()) return stack;
        var copy = stack.copy();
        copy.setDamageValue(0);
        return copy;
    }

    // Ask the existing sort transaction to visit only duplicate stacks. Route any emptied
    // slots to the end so unrelated stacks and existing gaps remain exactly where they were.
    private Sort consolidate(List<Slot> storage, ServerPlayer player) {
        var groups = new LinkedHashMap<Equivalence.Wrapper<ItemStack>, List<Slot>>();
        for (var slot : storage) {
            if (slot.hasItem() && slot.isActive() && slot.mayPickup(player) && !DesktopItemSources.isSlotLocked(player, slot))
                groups.computeIfAbsent(items.wrap(slot.getItem()), key -> new ArrayList<>()).add(slot);
        }
        var range = new ArrayList<Integer>();
        var empty = new ArrayList<Integer>();
        for (var group : groups.values()) {
            if (group.size() < 2) continue;
            long count = group.stream().mapToLong(slot -> slot.getItem().getCount()).sum();
            for (var slot : group) {
                (count > 0 ? range : empty).add(slot.index);
                count -= Math.min(slot.getItem().getMaxStackSize(), slot.getMaxStackSize(slot.getItem()));
            }
        }
        range.addAll(empty);
        return new Sort(range, STABLE);
    }
}
