package com.salts_inventory_update.compat.nativewindows;

import com.google.common.base.Equivalence;
import java.nio.ByteBuffer;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Share client-only sort preferences without trusting client-provided contents. */
final class StorageRanks {
    private StorageRanks() {}

    // Transmit only the preferred order, never stacks. Both sides index the real menu slot list.
    static byte[] order(AbstractContainerMenu menu, Comparator<ItemStack> comparator) {
        int size = menu.slots.size();
        ByteBuffer buffer = ByteBuffer.allocate(1 + size * 2);
        buffer.put((byte) 0);
        var sorted = menu.slots.stream().filter(slot -> slot.hasItem())
            .sorted(Comparator.comparing(Slot::getItem, comparator)).toList();
        for (int i = 0; i < size; i++) buffer.putShort((short) -1);
        for (int rank = 0; rank < sorted.size(); rank++) {
            int index = sorted.get(rank).index;
            if (index >= 0 && index < size) buffer.putShort(1 + 2 * index, (short) rank);
        }
        return buffer.array();
    }

    static boolean valid(byte[] data, int size) {
        if (size <= 0 || size > Short.MAX_VALUE || data.length == 0 || data[0] != 0) return false;
        if (data.length != 1 + size * 2) return false;
        ByteBuffer buffer = ByteBuffer.wrap(data, 1, size * 2);
        while (buffer.hasRemaining()) {
            short rank = buffer.getShort();
            if (rank < -1 || rank >= size) return false;
        }
        return true;
    }

    static Comparator<ItemStack> decode(byte[] data, AbstractContainerMenu menu,
            Equivalence<ItemStack> stackable, Comparator<ItemStack> fallback) {
        ByteBuffer buffer = ByteBuffer.wrap(data, 1, data.length - 1);
        Map<Equivalence.Wrapper<ItemStack>, Integer> ranks = new HashMap<>();
        for (var slot : menu.slots) {
            short rank = buffer.getShort();
            if (rank >= 0 && slot.hasItem()) ranks.merge(stackable.wrap(slot.getItem().copy()), (int) rank, Math::min);
        }
        return Comparator.comparingInt((ItemStack stack) ->
            ranks.getOrDefault(stackable.wrap(stack), Integer.MAX_VALUE)).thenComparing(fallback);
    }
}
