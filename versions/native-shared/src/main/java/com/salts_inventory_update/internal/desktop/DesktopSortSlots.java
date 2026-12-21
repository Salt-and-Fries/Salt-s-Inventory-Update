package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.world.inventory.*;

/** Explicit storage/output roles, shared by the client and authoritative server. */
public final class DesktopSortSlots {
    private static final Map<MenuType<?>, BiPredicate<AbstractContainerMenu, Slot>> STORAGE = new HashMap<>();
    private DesktopSortSlots() {}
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
        var explicit = adapter(menu);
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
        if (DesktopMenuBindings.isVirtualSlot(menu, slot)) return false;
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
