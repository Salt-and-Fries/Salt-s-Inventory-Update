package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** A single scan of eligible, occupied ingredient slots. The caller chooses the visible, authorized menus. */
public final class RecipeSourcePool {
    private final Player player;
    private final Set<PhysicalSlotKey> excluded;
    private final Map<PhysicalSlotKey, Slot> slots = new LinkedHashMap<>();

    public RecipeSourcePool(Player player, Set<PhysicalSlotKey> excluded) {
        this.player = player;
        this.excluded = excluded;
    }

    public void collect(AbstractContainerMenu menu) {
        for (int i = 0, size = DesktopMenuBindings.size(menu); i < size; i++) {
            Slot slot = DesktopMenuBindings.slot(menu, i);
            if (slot == null || !slot.hasItem() || DesktopMenuBindings.isVirtualSlot(menu, slot)
                || !ContextualRecipeSources.eligible(player, slot, false)) continue;
            var key = PhysicalSlotKey.of(menu, slot);
            if (key.owner() != null && key.index() >= 0 && !excluded.contains(key)) slots.putIfAbsent(key, slot);
        }
    }

    public List<Slot> slots() {
        return List.copyOf(slots.values());
    }
}
