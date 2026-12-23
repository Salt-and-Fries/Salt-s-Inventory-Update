package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Refurbished Furniture keeps category choices across openings but applies them only to the
 * current ItemPickerMenu. Borrow its categories and artwork, never its current screen or menu. */
abstract class FurnitureFilters implements DesktopBuiltinAttachment {
    // Selected tabs have an open right edge. Join the same four pixels to the frame as
    // the original, and center the 113px strip on the 124px SIU body between the tab rows.
    private static final int LEFT = -28, TOP = -18, ROWS = 4, STEP = 29, FIRST = TOP + 23, LAST = FIRST + ROWS * STEP;
    private static final List<DesktopWindowRegion> REGIONS = List.of(
        DesktopWindowRegion.visualAndInteractive(LEFT + 6, TOP, 20, 20).withRole(DesktopHitRole.CONTROL),
        DesktopWindowRegion.visualAndInteractive(LEFT, FIRST, 32, ROWS * STEP - 3).withRole(DesktopHitRole.CONTROL),
        DesktopWindowRegion.visualAndInteractive(LEFT + 6, LAST, 20, 20).withRole(DesktopHitRole.CONTROL));
    private static final int UP = -2, DOWN = -1, NONE = -3;

    private record Filter(Object original, Object display, TagKey<Item> tag, Button button, List<Component> tooltip) {}

    static final class Bindings {
        private final Method get, enabled, set, tag, icon, main;
        private final Field categories, entry;
        private final Constructor<?> arrow, button, category;
        private final boolean supplier;
        private CreativeModeTab owner;

        static Bindings bind(boolean supplier) {
            try {
                return new Bindings(supplier);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Refurbished Furniture creative controls", failure);
            }
        }

        private Bindings(boolean supplier) throws ReflectiveOperationException {
            String root = "com.mrcrayfish.furniture.refurbished.";
            var filters = Class.forName(root + "client.CreativeFilters");
            var type = Class.forName(filters.getName() + "$FilterCategory");
            this.supplier = supplier;
            get = filters.getMethod("get");
            categories = filters.getDeclaredField("categories");
            categories.setAccessible(true);
            entry = Class.forName(root + "core.ModCreativeTabs", false, filters.getClassLoader()).getField("MAIN");
            main = entry.getType().getMethod("get");
            enabled = type.getMethod("isEnabled");
            set = type.getMethod("setEnabled", boolean.class);
            tag = type.getMethod("getTag");
            icon = type.getMethod("getIcon");
            category = type.getConstructor(TagKey.class, supplier ? Supplier.class : ItemStack.class);
            button = Class.forName(filters.getName() + "$FilterTab")
                .getDeclaredConstructor(int.class, int.class, type, Button.OnPress.class);
            button.setAccessible(true);
            arrow = Class.forName(root + "client.gui.widget.IconButton")
                .getConstructor(int.class, int.class, int.class, int.class, Button.OnPress.class);
        }

        private boolean owns(CreativeModeTab tab) {
            if (owner == null) {
                try {
                    owner = (CreativeModeTab) main.invoke(entry.get(null));
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot resolve Refurbished Furniture creative tab", failure);
                }
            }
            return tab == owner;
        }

        @SuppressWarnings("unchecked")
        private Filter filter(Object source) throws ReflectiveOperationException {
            var key = (TagKey<Item>) tag.invoke(source);
            var stack = (ItemStack) icon.invoke(source);
            // FilterTab installs itself back onto its category. Keep the original widget owned by
            // the vanilla Creative screen and give this window a private presentation instead.
            Supplier<ItemStack> fixed = () -> stack;
            Object display = category.newInstance(key, supplier ? fixed : stack);
            var widget = (Button) button.newInstance(0, 0, display, (Button.OnPress) ignored -> {});
            String name = "filterCategory." + key.location().getNamespace() + "." + key.location().getPath().replace('/', '.');
            return new Filter(source, display, key, widget, List.of(Component.translatable(name),
                Component.translatable(name + ".desc").withStyle(ChatFormatting.GRAY)));
        }
    }

    private final Bindings bindings;
    private Filter[] filters;
    private Button up, down;
    private int offset;
    private Collection<ItemStack> contents;
    private int size;
    private Set<Item> selected;

    FurnitureFilters(Bindings bindings) { this.bindings = bindings; }

    private void initialize() throws ReflectiveOperationException {
        var source = (List<?>) bindings.categories.get(bindings.get.invoke(null));
        var built = new Filter[source.size()];
        for (int i = 0; i < source.size(); i++) built[i] = bindings.filter(source.get(i));
        up = (Button) bindings.arrow.newInstance(0, 0, 0, 0, (Button.OnPress) ignored -> {});
        down = (Button) bindings.arrow.newInstance(0, 0, 10, 0, (Button.OnPress) ignored -> {});
        filters = built;
    }

    @Override public Set<Item> creativeCategoryFilter(CreativeModeTab tab) {
        if (!bindings.owns(tab)) return null;
        var items = tab.getDisplayItems();
        if (items == contents && items.size() == size && selected != null) return selected;
        try {
            if (filters == null) initialize();
            var allowed = new HashSet<Item>();
            for (var filter : filters) {
                boolean active = (boolean) bindings.enabled.invoke(filter.original);
                bindings.set.invoke(filter.display, active);
                if (active) for (var stack : items) if (stack.is(filter.tag)) allowed.add(stack.getItem());
            }
            contents = items;
            size = items.size();
            return selected = Set.copyOf(allowed);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Refurbished Furniture categories", failure);
        }
    }

    private DesktopCreativeGrid current(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var grid = c.creativeGrid();
        return grid != null && bindings.owns(grid.tab()) && filters != null ? grid : null;
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        contents = null;
        selected = null;
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return current(c) == null ? List.of() : REGIONS;
    }

    private int hit(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (REGIONS.get(0).contains(c.windowX(), c.windowY(), x, y)) return UP;
        if (REGIONS.get(2).contains(c.windowX(), c.windowY(), x, y)) return DOWN;
        if (!REGIONS.get(1).contains(c.windowX(), c.windowY(), x, y)) return NONE;
        int dy = (int) (y - c.windowY() - FIRST);
        return dy % STEP < 26 ? offset + dy / STEP : NONE;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return current(c) != null && hit(c, x, y) != NONE;
    }

    @Override public boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu, Void> c,
                                            double x, double y, double dx, double dy) {
        if (current(c) == null || dy == 0 || !REGIONS.get(1).contains(c.windowX(), c.windowY(), x, y)) return false;
        offset = Math.max(0, Math.min(filters.length - ROWS, offset - (int) Math.signum(dy)));
        return true;
    }

    protected final boolean click(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        var grid = current(c);
        if (grid == null || button != 0) return false;
        int index = hit(c, x, y);
        if (index == NONE || index >= filters.length) return false;
        if (index == UP || index == DOWN) {
            int next = offset + (index == UP ? -1 : 1);
            if (next < 0 || next > filters.length - ROWS) return true;
            offset = next;
            (index == UP ? up : down).playDownSound(c.minecraft().getSoundManager());
            return true;
        }
        try {
            var target = filters[index];
            if (c.shiftDown() || c.ctrlDown()) {
                bindings.set.invoke(target.original, !(boolean) bindings.enabled.invoke(target.original));
            } else {
                for (var filter : filters) bindings.set.invoke(filter.original, filter == target);
            }
            selected = null;
            c.scrollCreativeGrid(grid.tab(), 0);
            target.button.playDownSound(c.minecraft().getSoundManager());
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change Refurbished Furniture category", failure);
        }
    }

    protected abstract void draw(Button button, DesktopRenderContext<AbstractContainerMenu, Void> c);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (current(c) == null) return;
        int x = c.windowX() + LEFT;
        up.setPosition(x + 6, c.windowY() + TOP);
        down.setPosition(x + 6, c.windowY() + LAST);
        up.active = offset > 0;
        down.active = offset + ROWS < filters.length;
        draw(up, c);
        draw(down, c);
        for (int row = 0; row < ROWS && offset + row < filters.length; row++) {
            var widget = filters[offset + row].button;
            widget.setPosition(x, c.windowY() + FIRST + STEP * row);
            draw(widget, c);
        }
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (current(c) == null) return false;
        int index = hit(c, x, y);
        if (index < 0 || index >= filters.length) return false;
        c.tooltip(filters[index].tooltip, x, y);
        return true;
    }
}
