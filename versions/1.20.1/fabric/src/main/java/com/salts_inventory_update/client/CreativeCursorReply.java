package com.salts_inventory_update.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** A single optimistic Creative cursor, and only the slots touched before the server replies. */
final class CreativeCursorReply {
    private record Target(Slot slot, ItemStack previous) {}
    private final AbstractContainerMenu menu;
    private final ItemStack expected;
    private final long sentAt;
    private @Nullable Map<Integer, Target> targets;

    CreativeCursorReply(AbstractContainerMenu menu, ItemStack expected, long sentAt) {
        this.menu = menu;
        this.expected = expected;
        this.sentAt = sentAt;
    }

    boolean remember(int index, ItemStack cursor) {
        if (index < 0 || index >= menu.slots.size() || !ItemStack.matches(expected, cursor)) return false;
        if (targets == null) targets = new HashMap<>();
        targets.computeIfAbsent(index, id -> {
            Slot slot = menu.getSlot(id);
            return new Target(slot, slot.getItem().copy());
        });
        return true;
    }

    boolean expired(long now) { return now - sentAt >= 10_000_000_000L; }

    boolean accepts(AbstractContainerMenu current, ItemStack cursor, long now) {
        if (current != menu || expired(now) || !ItemStack.matches(expected, cursor)) return false;
        if (targets == null) return true;
        for (var entry : targets.entrySet()) {
            if (entry.getKey() >= current.slots.size()) return false;
            Slot slot = current.getSlot(entry.getKey());
            Target target = entry.getValue();
            if (slot != target.slot || !slot.isActive() || !ItemStack.matches(target.previous, slot.getItem())) return false;
        }
        return true;
    }
}
