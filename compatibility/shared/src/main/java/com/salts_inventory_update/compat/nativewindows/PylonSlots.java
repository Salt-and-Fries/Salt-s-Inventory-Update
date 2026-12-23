package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** In 4.x and 5.x the player rows and machine slots all report the same empty
 * vanilla container. Unwrap their real owners for tray separation and transfers. */
public record PylonSlots(Function<Slot, Object> owner)
        implements DesktopMenuBindings.SlotAccess, DesktopMenuBindings.GesturePolicy {
    static final String MOD = "pylons";
    static final List<String> MENUS = List.of("pylons:harvester_pylon", "pylons:infusion_pylon",
            "pylons:interdiction_pylon", "pylons:expulsion_pylon", "pylons:protection_pylon");

    public static void bind(Function<Slot, Object> owner) {
        CompatibilityRegistrations.register(MOD, () -> {
            var slots = new PylonSlots(owner);
            for (var id : MENUS) {
                var type = NativeMenuSupport.type(id);
                if (type != null) DesktopMenuBindings.register(type, slots, true, null, null, slots);
            }
        });
    }

    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
    @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory inventory) {
        return owner.apply(slot) == inventory;
    }
    @Override public Object physicalOwner(AbstractContainerMenu menu, Slot slot) { return owner.apply(slot); }
    @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
    @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) { return false; }
}
