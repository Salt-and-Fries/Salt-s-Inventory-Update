package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Each row is a saved hotbar. Reordering either the stacks or the templates
 * would assign them to different keys when a player next loads that bank. */
public final class VestMenus {
    public static final String MOD = "utilityvest";
    private static final List<String> ROWS = List.of("one", "two", "three", "four", "five");

    private VestMenus() {}

    public static String[] paths() {
        return ROWS.stream().flatMap(size -> Stream.of("inventory_menu_" + size, "filter_menu_" + size))
                .toArray(String[]::new);
    }

    public static void bind(WrappedInventorySlots owners) {
        CompatibilityRegistrations.register(MOD, () -> {
            for (String path : paths()) {
                var type = NativeMenuSupport.type(MOD + ":" + path);
                if (type == null) continue;
                DesktopMenuBindings.register(type, new Slots(owners, path.startsWith("filter_")), true, null, null, owners);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            }
        });
    }

    private record Slots(WrappedInventorySlots owners, boolean filter) implements DesktopMenuBindings.SlotAccess {
        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

        @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory inventory) {
            return owners.isPlayerInventorySlot(menu, slot, inventory);
        }

        @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
            return filter && slot.index >= 0 && slot.index < menu.slots.size() - 36;
        }
    }
}
