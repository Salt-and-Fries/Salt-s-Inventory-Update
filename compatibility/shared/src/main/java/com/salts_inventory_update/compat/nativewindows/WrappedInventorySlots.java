package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Loader-backed slots can report the same placeholder container and index. */
public record WrappedInventorySlots(Function<Slot, Object> owner, ToIntFunction<Slot> index,
        BiPredicate<AbstractContainerMenu, Slot> targetedSource)
        implements DesktopMenuBindings.SlotAccess, DesktopMenuBindings.GesturePolicy {
    public WrappedInventorySlots(Function<Slot, Object> owner, ToIntFunction<Slot> index) {
        this(owner, index, (menu, slot) -> false);
    }

    public WrappedInventorySlots(Function<Slot, Object> owner) {
        this(owner, Slot::getContainerSlot);
    }

    /** Bind ordinary loader-backed slots after deferred menu registration. */
    public void bind(String mod, String path) {
        CompatibilityRegistrations.register(mod, () -> {
            var type = NativeMenuSupport.type(mod + ":" + path);
            if (type != null) bind(type);
        });
    }

    public void bind(MenuType<?> type) {
        DesktopMenuBindings.register(type, this, true, null, null, this);
    }

    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
    @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory inventory) {
        return owner.apply(slot) == inventory;
    }
    @Override public Object physicalOwner(AbstractContainerMenu menu, Slot slot) { return owner.apply(slot); }
    @Override public int physicalIndex(AbstractContainerMenu menu, Slot slot) { return index.applyAsInt(slot); }
    @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
    @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) {
        return targetedSource.test(menu, slot);
    }
}
