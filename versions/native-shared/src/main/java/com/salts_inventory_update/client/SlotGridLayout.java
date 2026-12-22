package com.salts_inventory_update.client;

import static com.salts_inventory_update.client.InventoryDesktopScreen.SLOT_SIZE;

import com.salts_inventory_update.api.client.desktop.DesktopSlotHit;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** The same compact grid drives drawing, pointer hits and controller navigation. */
record SlotGridLayout(int columns, int visibleRows, int totalRows, int slotCount) {
    static SlotGridLayout fit(int width, int height, int count, int scrollbarWidth) {
        int visible = Math.max(1, height / SLOT_SIZE);
        int columns = Math.max(1, width / SLOT_SIZE);
        if (count > (long) columns * visible) columns = Math.max(1, (width - scrollbarWidth) / SLOT_SIZE);
        int rows = count == 0 ? 0 : 1 + (count - 1) / columns;
        return new SlotGridLayout(columns, visible, rows, count);
    }

    int maxScrollRow() { return Math.max(0, totalRows - visibleRows); }
    boolean scrollable() { return totalRows > visibleRows; }
    int first(int scrollRow) { return scrollRow * columns; }
    int end(int scrollRow, int size) {
        return (int) Math.min(size, ((long) scrollRow + visibleRows) * columns);
    }
    int x(int index) { return index % columns * SLOT_SIZE; }
    int y(int index, int scrollRow) { return (index / columns - scrollRow) * SLOT_SIZE; }

    /** The one-pixel border belongs to the slot on its right or below. */
    int indexAt(double x, double y, int scrollRow, int size) {
        if (!(x >= -1 && y >= -1 && x < (long) columns * SLOT_SIZE - 1
                && y < (long) visibleRows * SLOT_SIZE - 1)) return -1;
        int column = (int) ((x + 1) / SLOT_SIZE);
        int row = (int) ((y + 1) / SLOT_SIZE);
        long index = ((long) scrollRow + row) * columns + column;
        return index < size ? (int) index : -1;
    }

    /** Only for the plain player inventory. Custom surfaces still decide occlusion via their hit tester. */
    List<DesktopSlotHit> inventoryTargets(AbstractContainerMenu menu, List<Slot> inventory, int left, int top,
                                         int scrollRow, List<Slot> hotbar, int hotbarX, int hotbarY) {
        List<DesktopSlotHit> targets = new ArrayList<>();
        int end = end(scrollRow, inventory.size());
        for (int i = first(scrollRow); i < end; i++) {
            add(targets, menu, inventory.get(i), left + x(i), top + y(i, scrollRow));
        }
        for (Slot slot : hotbar) {
            add(targets, menu, slot, hotbarX + slot.getContainerSlot() * SLOT_SIZE, hotbarY);
        }
        return List.copyOf(targets);
    }

    static java.util.Map<Integer, DesktopWindowBounds> itemBounds(List<DesktopSlotHit> targets) {
        var bounds = new java.util.HashMap<Integer, DesktopWindowBounds>();
        for (var hit : targets) bounds.put(hit.menuSlotId(), new DesktopWindowBounds(hit.x(), hit.y(), 16, 16));
        return bounds;
    }

    private static void add(List<DesktopSlotHit> targets, AbstractContainerMenu menu, Slot slot, int x, int y) {
        if (!slot.isActive()) return;
        int id = DesktopMenuBindings.indexOf(menu, slot);
        if (id >= 0) targets.add(new DesktopSlotHit(id, x, y));
    }
}
