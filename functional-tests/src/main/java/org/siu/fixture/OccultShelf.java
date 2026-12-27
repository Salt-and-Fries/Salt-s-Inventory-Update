package org.siu.fixture;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Exercise the original terminal's list beyond even the largest nine-row layout. */
public final class OccultShelf {
    private static final List<String> COLORS = List.of("white", "orange", "magenta", "light_blue",
        "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");
    private static final List<String> KINDS = List.of("wool", "concrete", "carpet", "stained_glass",
        "stained_glass_pane", "terracotta", "glazed_terracotta", "concrete_powder", "dye");
    private static final int TYPES = COLORS.size() * KINDS.size();
    public static final int COUNT = 7;
    private final Set<Item> visible = new HashSet<>();
    private final String version;
    private int rows;
    private Item target;
    private Point tail;

    public OccultShelf(String version) { this.version = version; }
    public boolean adjustable() { return !version.equals("1.20.1"); }

    /** Use the controller's own insert path after its stabilizer initialization tick. */
    public void fill(Level level, BlockPos origin, Function<String, Item> items) {
        try {
            var host = level.getBlockEntity(origin);
            var type = host.getClass();
            if (adjustable()) type.getMethod("setStorageLimits", int.class, long.class).invoke(host, TYPES, (long) TYPES * COUNT);
            else type.getMethod("setMaxSlots", int.class).invoke(host, TYPES);
            var insert = type.getMethod("insertStack", ItemStack.class, boolean.class);
            for (var kind : KINDS) for (var color : COLORS) {
                var stack = new ItemStack(items.apply("minecraft:" + color + "_" + kind), COUNT);
                if (stack.isEmpty() || (int) insert.invoke(host, stack, false) != 0)
                    throw new IllegalStateException("Cannot fill Occultism listing with " + color + " " + kind);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot fill Occultism controller", failure);
        }
    }

    private static Object field(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException inherited) {
                continue;
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException(name, failure);
            }
        }
        throw new IllegalStateException("Missing terminal field " + name);
    }

    private List<?> cells(Object view) {
        return (List<?>) (version.startsWith("26.") ? field(field(view, "itemGrid"), "slots") : field(view, "itemSlots"));
    }

    public boolean ready(Object view, AbstractContainerMenu menu) {
        try {
            var cache = menu.getClass().getMethod("getClientStorageCache").invoke(menu);
            if (cache == null || ((List<?>) cache.getClass().getMethod("stacks").invoke(cache)).size() != TYPES) return false;
            var slots = cells(view);
            if (slots == null || slots.isEmpty()) return false;
            rows = (int) field(view, "rows");
            return !((ItemStack) field(slots.get(0), "stack")).isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing terminal snapshot", failure);
        }
    }

    public AbstractWidget rowButton(Object view) {
        return (AbstractWidget) field(view, version.startsWith("26.") ? "rowsCountButton" : "rowCountButton");
    }

    public int rowChange() { return rows == 9 ? -8 : 1; }
    public boolean changed(Object view) { return (int) field(view, "rows") == rows + rowChange(); }

    public record Point(int x, int y) {}
    private static Point center(Object cell) {
        return new Point((int) field(cell, "x") + 8, (int) field(cell, "y") + 8);
    }

    public Point first(Object view) { return center(cells(view).get(0)); }

    public Point tail() { return tail; }

    public void remember(Object view) {
        for (var cell : cells(view)) {
            var stack = (ItemStack) field(cell, "stack");
            if (!stack.isEmpty()) visible.add(stack.getItem());
        }
        int capacity = (int) field(view, "rows") * (int) field(view, "columns");
        if (visible.size() != capacity || capacity >= TYPES)
            throw new IllegalStateException("Unexpected terminal page " + visible.size() + "/" + capacity);
    }

    public boolean scrolled(Object view) {
        var cells = cells(view);
        for (int index = cells.size() - 1; index >= 0; index--) {
            var stack = (ItemStack) field(cells.get(index), "stack");
            if (stack.isEmpty()) continue;
            if (visible.contains(stack.getItem())) return false;
            target = stack.getItem();
            tail = center(cells.get(index));
            return true;
        }
        return false;
    }

    public boolean pointed(Object view) { return ((ItemStack) field(view, "stackUnderMouse")).is(target); }
    public boolean held(ItemStack stack, int count) { return stack.is(target) && stack.getCount() == count; }

    public boolean taken(Level level, BlockPos origin, AbstractContainerMenu menu, ItemStack cursor, int count) {
        try {
            var host = menu.getClass().getMethod("getStorageController").invoke(menu);
            if (host != level.getBlockEntity(origin) || !held(cursor, count)) return false;
            var stacks = (List<?>) host.getClass().getMethod("getStacks").invoke(host);
            int other = 0;
            int selected = 0;
            for (var entry : stacks) {
                var stack = (ItemStack) entry;
                if (stack.isEmpty()) continue;
                if (stack.is(target)) selected += stack.getCount();
                else if (stack.getCount() == COUNT) other++;
                else return false;
            }
            return selected + count == COUNT && other == TYPES - 1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing terminal inventory", failure);
        }
    }
}
