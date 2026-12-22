package com.salts_inventory_update.compat.nativewindows;

import static com.salts_inventory_update.compat.nativewindows.EssentialsActions.*;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Use the active Kuma bindings and Inventory Essentials config on real desktop slots. */
abstract class EssentialsControls implements DesktopBuiltinAttachment {
    static final class Bindings {
        private final Map<Byte, Field> keys = new LinkedHashMap<>();
        private final EssentialsActions rules;
        private final Method key, mouse, held, config, comparator, bundle;
        private final Field drag, outside, mode, bundles, defaultOrder;
        private final boolean events;

        static Bindings bind(BiPredicate<ItemStack, ItemStack> same, Class<?> input) {
            try {
                return new Bindings(EssentialsActions.bind(same), input);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Inventory Essentials bindings", failure);
            }
        }

        private Bindings(EssentialsActions rules, Class<?> input) throws ReflectiveOperationException {
            this.rules = rules;
            var mappings = type("client.ModKeyMappings");
            keys.put(TYPE, mappings.getField("keyBulkTransfer"));
            keys.put(EACH, mappings.getField("keyBulkTransferSingle"));
            keys.put(ALL, mappings.getField("keyBulkTransferAll"));
            keys.put(SINGLE, mappings.getField("keySingleTransfer"));
            keys.put(DROP, mappings.getField("keyBulkDrop"));
            keys.put(SORT, mappings.getField("keySortInventory"));
            drag = mappings.getField("keyDragTransfer");
            outside = mappings.getField("keyScreenBulkDrop");
            for (var field : mappings.getFields()) if (field.getName().equals("keyRestockContainer")) {
                keys.put(RESTOCK, field);
                keys.put(REFILL, mappings.getField("keyRestockInventory"));
                keys.put(DUMP, mappings.getField("keyDumpToContainer"));
            }
            var managed = drag.getType();
            events = input != null;
            held = managed.getMethod("isActiveAndDown");
            key = events ? managed.getMethod("isActiveAndMatchesInput", input)
                : managed.getMethod("isActiveAndMatchesKey", int.class, int.class, int.class);
            mouse = events ? key : managed.getMethod("isActiveAndMatchesMouse", int.class);
            config = type("InventoryEssentialsConfig").getMethod("getActive");
            var fields = config.getReturnType().getFields();
            mode = java.util.Arrays.stream(fields).filter(f -> f.getName().equals("inventorySorting")).findFirst().orElse(null);
            bundles = java.util.Arrays.stream(fields).filter(f -> f.getName().equals("enableBundleDrag")).findFirst().orElse(null);
            bundle = bundles == null || mode == null ? null : type("InventoryUtils").getMethod("isBundle", ItemStack.class);
            if (mode == null) {
                defaultOrder = type("client.ClientInventorySorting").getDeclaredField("defaultComparator");
                defaultOrder.setAccessible(true);
                comparator = null;
            } else {
                defaultOrder = null;
                comparator = type("client.sorting.ClientInventorySorting").getDeclaredMethod("getComparator", mode.getType());
                comparator.setAccessible(true);
            }
        }

        byte match(boolean pointer, Object event, int code, int scan, int modifiers) throws ReflectiveOperationException {
            var method = pointer ? mouse : key;
            Object[] args = events ? new Object[] { event } : pointer ? new Object[] { code } : new Object[] { code, scan, modifiers };
            for (var entry : keys.entrySet()) {
                var mapping = entry.getValue().get(null);
                if (mapping != null && (boolean) method.invoke(mapping, args) && rules.enabled(entry.getKey())) return entry.getKey();
            }
            return -1;
        }

        @SuppressWarnings("unchecked")
        byte[] sort(AbstractContainerMenu menu) throws ReflectiveOperationException {
            if (mode == null) return StorageRanks.order(menu, (Comparator<ItemStack>) defaultOrder.get(null));
            var order = (Enum<?>) mode.get(config.invoke(null));
            return switch (order.name()) {
                case "CONSOLIDATE_ONLY" -> new byte[] { CONSOLIDATE };
                // Groups with equal priority keep their first occurrence in the real menu.
                case "RETAIN_ORDER" -> StorageRanks.order(menu, (a, b) -> 0);
                default -> StorageRanks.order(menu, (Comparator<ItemStack>) comparator.invoke(null, order));
            };
        }
    }

    private final Bindings bindings;
    EssentialsControls(Bindings bindings) { this.bindings = bindings; }

    protected abstract boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data);
    protected abstract boolean transfer(DesktopInputContext<AbstractContainerMenu, Void> c, int slot,
        java.util.function.Function<DesktopInputContext.TransferTarget, byte[]> data);
    protected abstract boolean armor(DesktopInputContext<AbstractContainerMenu, Void> c, int slot, byte op);
    protected abstract boolean drop(DesktopInputContext<AbstractContainerMenu, Void> c, int slot);
    protected abstract boolean pick(DesktopInputContext<AbstractContainerMenu, Void> c, int slot, int button);

    private boolean active(DesktopInputContext<AbstractContainerMenu, Void> c) {
        var player = c.minecraft().player;
        return player != null && !player.isCreative() && !player.isSpectator() && c.visible() && !c.companion()
            && c.inventoryAvailable() && bindings.rules.accepts(c.model());
    }

    private boolean valid(DesktopInputContext<AbstractContainerMenu, Void> c, Slot slot) {
        var player = c.minecraft().player;
        if (player == null || !bindings.rules.eligible(slot) || !slot.isActive() || !slot.mayPickup(player)
                || DesktopItemSources.isSlotLocked(player, slot)) return false;
        if (c.model() instanceof InventoryMenu)
            return slot.container == player.getInventory() && slot.getContainerSlot() >= 0 && slot.getContainerSlot() < 36;
        return !(slot.container instanceof Inventory);
    }

    protected final boolean outside(DesktopInputContext<AbstractContainerMenu, Void> c, Object event, int code) {
        if (c.carriedStack().isEmpty() || !active(c)) return false;
        try {
            var binding = bindings.outside.get(null);
            if (binding == null || !bindings.rules.enabled(OUTSIDE)
                    || !(boolean) bindings.mouse.invoke(binding, bindings.events ? event : code)) return false;
            return send(c, new byte[]{OUTSIDE, c.model() instanceof InventoryMenu ? INTERNAL : WITHDRAW});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot process Inventory Essentials outside drop", failure);
        }
    }

    private boolean armorGesture(DesktopInputContext<AbstractContainerMenu, Void> c, Slot slot, byte op) {
        if (!(c.model() instanceof InventoryMenu) || op != EACH && op != ALL || slot == null
                || !slot.hasItem() || slot.index < 5 || slot.index > 44) return false;
        if (slot.index < 9) return true;
        for (int i = 5; i <= 8; i++) {
            if (c.model().getSlot(i).mayPlace(slot.getItem())) return true;
        }
        return false;
    }

    protected final boolean shortcut(DesktopInputContext<AbstractContainerMenu, Void> c, int id, boolean pointer,
                                     Object event, int code, int scan, int modifiers) {
        if (!c.carriedStack().isEmpty()) return false;
        try {
            byte op = bindings.match(pointer, event, code, scan, modifiers);
            if (op < 0 || !active(c)) return false;
            boolean player = c.model() instanceof InventoryMenu;
            if (op == RESTOCK || op == REFILL || op == DUMP) {
                if (!player) return send(c, new byte[] {op});
                return transfer(c, id < 0 ? 9 : id, target ->
                    target == DesktopInputContext.TransferTarget.STORAGE ? new byte[] {op} : null);
            }
            if (id < 0 || id > Short.MAX_VALUE) return false;
            var anchor = c.menuSlot(id);
            boolean equipment = armorGesture(c, anchor, op);
            if (equipment && armor(c, id, op)) return true;
            if (!valid(c, anchor) || !bindings.rules.allowAnchor(op, anchor)) return false;
            if (op == SORT) {
                if (player && anchor.getContainerSlot() < 9) return false;
                return send(c, bindings.sort(c.model()));
            }
            if (op == DROP) {
                var stack = anchor.getItem().copy();
                if (!drop(c, id)) return false;
                for (var other : c.model().slots) {
                    if (other != anchor && other.hasItem() && bindings.rules.items.equivalent(stack, other.getItem())
                            && valid(c, other) && bindings.rules.related(anchor, other, false)) drop(c, other.index);
                }
                return true;
            }
            return transfer(c, id, target -> {
                // Never reinterpret a declined armor gesture as an inventory-wide move.
                if (equipment && target != DesktopInputContext.TransferTarget.STORAGE) return null;
                byte route = player ? target == DesktopInputContext.TransferTarget.STORAGE ? DEPOSIT : INTERNAL
                    : target == DesktopInputContext.TransferTarget.HOTBAR ? HOTBAR : WITHDRAW;
                return new byte[] {op, route, (byte) (id >>> 8), (byte) id};
            });
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot process Inventory Essentials shortcut", failure);
        }
    }

    /** Releases before the upstream bundle tag extension use only the vanilla tag. */
    protected boolean isBundle(ItemStack stack) throws ReflectiveOperationException {
        return bindings.bundle != null && (boolean) bindings.bundle.invoke(null, stack);
    }

    protected final boolean drag(DesktopInputContext<AbstractContainerMenu, Void> c, int id, int button) {
        if (button != 0 && button != 1 || !active(c)) return false;
        var slot = c.menuSlot(id);
        if (!valid(c, slot)) return false;
        try {
            if ((boolean) bindings.held.invoke(bindings.drag.get(null))) {
                return c.carriedStack().isEmpty() && slot.hasItem() && bindings.rules.enabled(DRAG) && c.quickMoveSlot(id);
            }
            if (bindings.bundles != null && !c.carriedStack().isEmpty() && isBundle(c.carriedStack())
                    && bindings.bundles.getBoolean(bindings.config.invoke(null)) && slot.hasItem() == (button == 0))
                return pick(c, id, button);
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot process Inventory Essentials drag binding", failure);
        }
    }
}
