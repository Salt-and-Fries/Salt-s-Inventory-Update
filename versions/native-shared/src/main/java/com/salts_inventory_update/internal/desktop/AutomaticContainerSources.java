package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Session-owned sources inferred from native containers or explicitly supplied by an item opener. */
public final class AutomaticContainerSources {
    private static final Map<AbstractContainerMenu, Source> SOURCES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final class Equipment implements AutoCloseable {
        final String key;
        final Supplier<ItemStack> current;
        final DesktopExternalItemSources.Lease lease;
        boolean invalid;
        boolean closed;

        Equipment(String key, Supplier<ItemStack> current, DesktopExternalItemSources.Lease lease) {
            this.key = key;
            this.current = current;
            this.lease = lease;
        }

        ItemStack live(ItemStack expected) {
            if (closed || invalid) return ItemStack.EMPTY;
            try {
                if (lease.isValid() && current.get() == expected) return expected;
            } catch (RuntimeException failure) {
                DesktopDiagnostics.report(DesktopDiagnostics.Level.ERROR, "desktop", "external-item-source",
                        "Equipment source validation failed. Closing the menu.", failure);
            }
            // The publisher may search inventory again in removed(). Never revive a stale owner.
            invalid = true;
            return ItemStack.EMPTY;
        }

        @Override public void close() {
            if (closed) return;
            closed = true;
            lease.close();
        }
    }
    private record Source(Player owner, BlockEntity block, int inventorySlot, ItemStack backing, Equipment equipment) {
        Source(Player owner, BlockEntity block, int inventorySlot, ItemStack backing) {
            this(owner, block, inventorySlot, backing, null);
        }
    }
    private static final ThreadLocal<Opening> OPENING = new ThreadLocal<>();

    private AutomaticContainerSources() { }

    private static final class Opening implements AutoCloseable {
        final Opening previous = OPENING.get();
        final Source source;
        AbstractContainerMenu menu;
        boolean transferred;

        Opening(Source source) {
            this.source = source;
            OPENING.set(this);
        }

        @Override public void close() {
            if (previous == null) OPENING.remove();
            else OPENING.set(previous);
            if (!transferred && source.equipment() != null) source.equipment().close();
        }
    }

    public static <T> T openFromItem(Player owner, ItemStack stack, T locked, java.util.function.Supplier<T> open) {
        if (!(owner instanceof ServerPlayer) || stack.isEmpty()) return open.get();
        var inventory = PhysicalPlayerInventory.get(owner);
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot) != stack) continue;
            if (DesktopItemSourceLocks.isInventorySlotLocked(owner, slot)) return locked;
            return open(new Source(owner, null, slot, stack), open);
        }
        // An accessory or an external inventory retains its own native ownership rules.
        return open.get();
    }

    public static <T> T openEquipped(ServerPlayer owner, String key, Supplier<ItemStack> current,
            DesktopExternalItemSources.Lease lease, Supplier<T> opener) {
        ItemStack stack;
        try {
            stack = current.get();
            if (key.isBlank() || stack.isEmpty() || !lease.isValid())
                throw new IllegalStateException("Missing equipment source");
        } catch (RuntimeException | Error failure) {
            lease.close();
            throw failure;
        }
        return open(new Source(owner, null, -1, stack, new Equipment(key, current, lease)), opener);
    }

    private static <T> T open(Source source, Supplier<T> opener) {
        try (var opening = new Opening(source)) {
            T result = opener.get();
            // Some use handlers return a transformed stack which the caller installs after openMenu.
            if (opening.menu != null && result instanceof ItemStack replacement && replacement != source.backing()) {
                SOURCES.replace(opening.menu, source, new Source(source.owner(), null, source.inventorySlot(),
                        replacement, source.equipment()));
            }
            opening.transferred = opening.menu != null;
            return result;
        }
    }

    public static String bindOpeningItem(ServerPlayer owner, AbstractContainerMenu menu) {
        Opening opening = OPENING.get();
        if (opening == null || opening.menu != null || opening.source.owner() != owner) return null;
        opening.menu = menu;
        SOURCES.put(menu, opening.source);
        Equipment equipment = opening.source.equipment();
        return "automatic-item:" + owner.getUUID() + ":" + (equipment == null
                ? opening.source.inventorySlot() : "equipment:" + equipment.key);
    }

    public static int itemSlot(AbstractContainerMenu menu) {
        Source source = SOURCES.get(menu);
        return source == null ? -1 : source.inventorySlot();
    }

    public static Predicate<ItemStack> itemFilter(AbstractContainerMenu menu, Predicate<ItemStack> filter) {
        Source source = SOURCES.get(menu);
        if (source == null || source.block() != null) return filter;
        return candidate -> !candidate.isEmpty() && candidate == liveItem(source) && filter.test(candidate);
    }

    public static String bind(ServerPlayer owner, AbstractContainerMenu menu, MenuProvider provider) {
        ItemStack declared = menu instanceof DesktopNativeItemSource source ? source.desktopSourceItem(owner) : ItemStack.EMPTY;
        var inventory = PhysicalPlayerInventory.get(owner);
        int slotIndex = sourceSlot(inventory, menu, provider, declared);
        if (slotIndex >= 0) {
            SOURCES.put(menu, new Source(owner, null, slotIndex, inventory.getItem(slotIndex)));
            return "automatic-item:" + owner.getUUID() + ":" + slotIndex;
        }
        if (menu instanceof DesktopNativeBlockSource source) {
            var position = source.desktopSourcePosition();
            if (position != null) {
                var level = owner.level();
                // A declared source that has already disappeared must remain invalid.
                var block = level.isLoaded(position) ? level.getBlockEntity(position) : null;
                SOURCES.put(menu, new Source(owner, block, -1, ItemStack.EMPTY));
                return null;
            }
        }
        BlockEntity block = provider instanceof BlockEntity be ? be : null;
        if (block == null) for (var slot : menu.slots) if (slot.container instanceof BlockEntity be) { block = be; break; }
        // Some native providers (for example a conductor's mounted toolbox)
        // are virtual block entities. They have their own menu validity rules
        // and are not the block entity placed at that position in the world.
        if (block != null && block.hasLevel() && block.getLevel().getBlockEntity(block.getBlockPos()) == block)
            SOURCES.put(menu, new Source(owner, block, -1, ItemStack.EMPTY));
        return null;
    }
    public static void bindClient(Player owner, AbstractContainerMenu menu, String key) {
        if (!key.startsWith("automatic-item:")) return;
        String prefix = "automatic-item:" + owner.getUUID() + ":";
        if (!key.startsWith(prefix) || key.startsWith("equipment:", prefix.length())) return;
        try {
            int slot = Integer.parseInt(key.substring(prefix.length()));
            if (slot >= 0 && slot < PhysicalPlayerInventory.get(owner).getContainerSize())
                SOURCES.put(menu, new Source(owner, null, slot, PhysicalPlayerInventory.get(owner).getItem(slot)));
        } catch (NumberFormatException ignored) { }
    }
    static int sourceSlot(Inventory inventory, Object menu, Object provider, ItemStack declared) {
        if (!declared.isEmpty()) return physicalSlot(inventory, declared);
        // A provider can also capture the same stack as a menu field.
        var source = menu instanceof DesktopNativeBlockSource block ? block : null;
        int slot = itemSlot(menu, inventory, source);
        return slot >= 0 ? slot : itemSlot(provider, inventory, source);
    }

    private static int physicalSlot(Inventory inventory, ItemStack stack) {
        for (int i = 0; i < inventory.getContainerSize(); i++)
            if (inventory.getItem(i) == stack) return i;
        return -1;
    }
    private static int itemSlot(Object instance, Inventory inventory, DesktopNativeBlockSource source) {
        for (Class<?> type = instance.getClass(); type != null && type != AbstractContainerMenu.class && type != Object.class; type = type.getSuperclass()) {
            for (var field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != ItemStack.class) continue;
                ItemStack stack;
                try {
                    if (!field.trySetAccessible()) continue;
                    stack = (ItemStack)field.get(instance);
                } catch (IllegalAccessException | SecurityException ignored) { continue; }
                if (stack == null || stack.isEmpty()) continue;
                int slot = physicalSlot(inventory, stack);
                if (slot >= 0 && (source == null || !source.desktopIsAuxiliaryItem(stack))) return slot;
            }
        }
        return -1;
    }
    public static boolean valid(AbstractContainerMenu menu) {
        Source source = SOURCES.get(menu); if (source == null) return true;
        if (source.block() != null) return source.block().hasLevel() && !source.block().isRemoved()
            && source.block().getLevel() == source.owner().level()
            && source.block().getLevel().isLoaded(source.block().getBlockPos())
            && Container.stillValidBlockEntity(source.block(), source.owner());
        return !liveItem(source).isEmpty();
    }

    private static ItemStack liveItem(Source source) {
        Equipment equipment = source.equipment();
        if (equipment != null) return equipment.live(source.backing());
        if (source.inventorySlot() < 0) return ItemStack.EMPTY;
        ItemStack current = PhysicalPlayerInventory.get(source.owner()).getItem(source.inventorySlot());
        boolean matches = source.owner() instanceof ServerPlayer
            ? current == source.backing() : current.is(source.backing().getItem());
        return matches ? current : ItemStack.EMPTY;
    }

    static boolean locksInRange(Player owner, int fromInclusive, int toExclusive) {
        synchronized (SOURCES) {
            for (Source source : SOURCES.values()) {
                if (source.owner() == owner && source.inventorySlot() >= 0
                    && source.inventorySlot() >= fromInclusive && source.inventorySlot() < toExclusive
                    && !liveItem(source).isEmpty()) return true;
            }
        }
        return false;
    }

    static boolean anyLockedSourceMatches(Player owner, Predicate<ItemStack> predicate) {
        // Native item menus may rewrite their host stack's components while open.
        // Match the current contents, with no caller callbacks under the source lock.
        ArrayList<ItemStack> items = null;
        synchronized (SOURCES) {
            for (Source source : SOURCES.values()) {
                if (source.owner() != owner || source.inventorySlot() < 0) continue;
                ItemStack current = liveItem(source);
                if (current.isEmpty()) continue;
                if (items == null) items = new ArrayList<>();
                items.add(current.copy());
            }
        }
        if (items != null) for (ItemStack item : items) if (predicate.test(item)) return true;
        return false;
    }
    /** Native item inventories may persist their contents into their locked backing stack on each slot write. */
    public static boolean permitsBackingTagUpdate(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot, ItemStack before) {
        Source source = SOURCES.get(menu);
        ItemStack current = slot.getItem();
        return source != null && source.inventorySlot() >= 0 && slot.container == PhysicalPlayerInventory.get(source.owner())
            && slot.getContainerSlot() == source.inventorySlot() && current == source.backing()
            && !current.isEmpty() && current.is(before.getItem()) && current.getCount() == before.getCount();
    }
    public static void release(AbstractContainerMenu menu) {
        Source source = SOURCES.remove(menu);
        try {
            if (source != null && source.equipment() != null) source.equipment().close();
        } finally {
            AutomaticContainerSupport.release(menu);
        }
    }
}
