package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Explicit storage/output roles, shared by the client and authoritative server. */
public final class DesktopSortSlots {
    private static final Map<MenuType<?>, BiPredicate<AbstractContainerMenu, Slot>> STORAGE = new HashMap<>();
    // An explicit type-wide policy. A machine may decline sorting but still supply ingredients.
    private static final BiPredicate<AbstractContainerMenu, Slot> MANUAL_STORAGE = (menu, slot) -> false;
    private static final Set<Block> MANUAL_CHESTS = ConcurrentHashMap.newKeySet();
    private DesktopSortSlots() {}

    public static void excludeChestStorage(Block block) {
        if (MANUAL_CHESTS.add(block)) {
            com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> MANUAL_CHESTS.remove(block));
        }
    }

    private record ManualRule(MenuType<?> type, Predicate<MenuProvider> owner) {}
    private static final CopyOnWriteArrayList<ManualRule> MANUAL_PROVIDERS = new CopyOnWriteArrayList<>();

    public static void excludeChestStorage(MenuType<?> type, Predicate<MenuProvider> owner) {
        var rule = new ManualRule(java.util.Objects.requireNonNull(type), java.util.Objects.requireNonNull(owner));
        if (MANUAL_PROVIDERS.addIfAbsent(rule))
            com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> MANUAL_PROVIDERS.remove(rule));
    }

    public interface ChestPolicy {
        void salts_inventory_update$markManualChest();
        boolean salts_inventory_update$manualChest();
    }

    public static void markManualChest(AbstractContainerMenu menu) {
        if (!(menu instanceof ChestMenu) || !(menu instanceof ChestPolicy policy))
            throw new IllegalArgumentException("Manual chest policy requires a chest menu");
        policy.salts_inventory_update$markManualChest();
    }

    public static void bindServerChest(AbstractContainerMenu menu, MenuProvider provider) {
        if (!(menu instanceof ChestMenu)) return;
        for (var rule : MANUAL_PROVIDERS) {
            if (rule.type == menu.getType() && rule.owner.test(provider)) {
                markManualChest(menu);
                return;
            }
        }
    }

    public static boolean manualOnly(AbstractContainerMenu menu) {
        return manualChest(menu) || adapter(menu) == MANUAL_STORAGE;
    }

    /** Only the instance-specific chest restriction travels in the opening packet. */
    public static boolean manualChest(AbstractContainerMenu menu) {
        if (!(menu instanceof ChestMenu chest)) return false;
        if (menu instanceof ChestPolicy policy && policy.salts_inventory_update$manualChest()) return true;
        return !MANUAL_CHESTS.isEmpty() && chest.getContainer() instanceof BlockEntity owner
                && MANUAL_CHESTS.contains(owner.getBlockState().getBlock());
    }

    public static void registerManualStorage(MenuType<?> type) {
        registerStorage(type, MANUAL_STORAGE);
    }

    public static synchronized void registerStorage(MenuType<?> type, BiPredicate<AbstractContainerMenu, Slot> slots) {
        java.util.Objects.requireNonNull(type); java.util.Objects.requireNonNull(slots);
        var previous = STORAGE.put(type, slots);
        com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopSortSlots.class) {
                if (STORAGE.get(type) != slots) return;
                if (previous == null) STORAGE.remove(type);
                else STORAGE.put(type, previous);
            }
        });
    }
    public static boolean isStorage(AbstractContainerMenu menu) {
        if (manualChest(menu)) return false;
        var explicit = adapter(menu);
        if (explicit == MANUAL_STORAGE) return false;
        if (explicit == null) return vanillaStorage(menu) || AutomaticContainerSupport.isStorage(menu);
        for (int i = 0, size = DesktopMenuBindings.size(menu); i < size; i++) {
            Slot slot = DesktopMenuBindings.slot(menu, i);
            if (slot != null && !DesktopMenuBindings.isVirtualSlot(menu, slot) && explicit.test(menu, slot)) return true;
        }
        return false;
    }

    private static boolean vanillaStorage(AbstractContainerMenu menu) {
        return menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu
            || menu instanceof HopperMenu || menu instanceof DispenserMenu;
    }
    private static synchronized BiPredicate<AbstractContainerMenu, Slot> adapter(AbstractContainerMenu menu) {
        if (menu instanceof InventoryMenu) return null;
        try { return STORAGE.get(menu.getType()); }
        catch (UnsupportedOperationException ignored) { return null; }
    }
    public static boolean isSource(AbstractContainerMenu menu) {
        return isStorage(menu) || menu instanceof AbstractFurnaceMenu || menu instanceof BrewingStandMenu;
    }
    public static boolean storageSlot(AbstractContainerMenu menu, Slot slot) {
        // Check only this slot. Calling isStorage here would rescan the menu for every candidate.
        if (manualChest(menu) || DesktopMenuBindings.isVirtualSlot(menu, slot)) return false;
        var explicit = adapter(menu);
        if (explicit != null) return explicit.test(menu, slot);
        if (AutomaticContainerSupport.isStorage(menu)) return AutomaticContainerSupport.storageSlot(menu, slot);
        return vanillaStorage(menu);
    }
    public static boolean sourceSlot(AbstractContainerMenu menu, Slot slot) {
        if (!(menu instanceof AbstractFurnaceMenu || menu instanceof BrewingStandMenu)) return storageSlot(menu, slot);
        if (DesktopMenuBindings.isVirtualSlot(menu, slot)) return false;
        int index = DesktopMenuBindings.indexOf(menu, slot);
        if (menu instanceof AbstractFurnaceMenu) return index == 2;
        return index >= 0 && index < 3;
    }
}
