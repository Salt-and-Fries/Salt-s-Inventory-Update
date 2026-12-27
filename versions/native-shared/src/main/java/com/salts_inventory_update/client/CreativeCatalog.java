package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Copy only the stacks leaving the native catalog. No tab or search results survive a refresh. */
public final class CreativeCatalog {
    private CreativeCatalog() {}

    /** Forge and NeoForge let a regular category expose its own name and tag indexes. */
    public interface CategorySearch {
        boolean supports(CreativeModeTab tab);
        List<ItemStack> find(CreativeModeTab tab, String query, boolean tags);
        default void rebuild() {}
    }

    private static @Nullable CategorySearch categorySearch;

    public static void installCategorySearch(@Nullable CategorySearch search) { categorySearch = search; }

    static void rebuilt() {
        if (categorySearch != null) categorySearch.rebuild();
    }

    private static boolean scoped(@Nullable CreativeModeTab tab) {
        return tab != null && tab.getType() == CreativeModeTab.Type.CATEGORY
                && categorySearch != null && categorySearch.supports(tab);
    }

    /** Loader-defined search tabs also opt out of owner labels in global Search tooltips. */
    public static boolean hasSearchBox(CreativeModeTab tab) {
        return tab.getType() == CreativeModeTab.Type.SEARCH || scoped(tab);
    }

    static Collection<ItemStack> categoryItems(CreativeModeTab tab, String text) {
        if (!scoped(tab) || text.isBlank()) return tab.getDisplayItems();
        String query = text.trim().toLowerCase(Locale.ROOT);
        boolean tags = query.startsWith("#");
        return categorySearch.find(tab, tags ? query.substring(1) : query, tags);
    }

    /** SIU remembers global Search through tab changes. Category text belongs to that tab alone. */
    static final class Queries {
        private String global = "";
        private String local = "";
        private @Nullable CreativeModeTab category;

        String forTab(@Nullable CreativeModeTab tab) {
            if (!scoped(tab)) return global;
            return category == tab ? local : "";
        }

        void remember(@Nullable CreativeModeTab tab, String value) {
            if (scoped(tab)) {
                category = tab;
                local = value;
            } else {
                global = value;
                category = null;
                local = "";
            }
        }
    }

    // Keep the stack-aware GUI call intact. Vanilla and both mod loaders call
    // Screen.getTooltipFromItem synchronously before scheduling the draw.
    private static final ThreadLocal<CreativeItem> HOVER = new ThreadLocal<>();

    static void withTooltip(CreativeItem hit, Runnable draw) {
        var previous = HOVER.get();
        HOVER.set(hit);
        try {
            draw.run();
        } finally {
            if (previous == null) HOVER.remove();
            else HOVER.set(previous);
        }
    }

    public static @Nullable CreativeItem tooltipFor(ItemStack stack) {
        var hit = HOVER.get();
        return hit != null && hit.stack() == stack ? hit : null;
    }

    /** Per-window selection. Only a change of native contents or immutable selection rebuilds the view. */
    static final class Selection {
        private final List<Set<Item>> filters = new ArrayList<>();
        private Collection<ItemStack> source;
        private int size;
        private List<ItemStack> entries = List.of();

        Collection<ItemStack> select(List<DesktopBuiltinAttachment> attachments, CreativeModeTab tab,
                                     Collection<ItemStack> catalog) {
            boolean changed = catalog != source || size != catalog.size();
            int active = 0;
            for (int i = 0; i < attachments.size(); i++) {
                var filter = attachments.get(i).creativeCategoryFilter(tab);
                if (filter == null) continue;
                if (active == filters.size()) {
                    filters.add(filter);
                    changed = true;
                } else if (filters.set(active, filter) != filter) changed = true;
                active++;
            }
            if (active < filters.size()) {
                filters.subList(active, filters.size()).clear();
                changed = true;
            }
            if (active == 0) {
                source = null;
                entries = List.of();
                return catalog;
            }
            if (changed) {
                var seen = new HashSet<Item>();
                var selected = new ArrayList<ItemStack>();
                outer: for (var stack : catalog) {
                    if (stack.isEmpty() || !seen.add(stack.getItem())) continue;
                    for (var filter : filters) if (!filter.contains(stack.getItem())) continue outer;
                    selected.add(stack);
                }
                entries = List.copyOf(selected);
                size = catalog.size();
                source = catalog;
            }
            return entries;
        }
    }

    static void draw(List<DesktopBuiltinAttachment> attachments, CreativeModeTab.Type type, Runnable cells) {
        if (type == CreativeModeTab.Type.CATEGORY || type == CreativeModeTab.Type.SEARCH)
            draw(attachments, 0, cells);
        else cells.run();
    }

    private static void draw(List<DesktopBuiltinAttachment> attachments, int start, Runnable cells) {
        for (int i = start; i < attachments.size(); i++) {
            Runnable close = attachments.get(i).beginCreativeCatalog();
            if (close == null) continue;
            try {
                draw(attachments, i + 1, cells);
            } finally {
                close.run();
            }
            return;
        }
        cells.run();
    }

    static ItemStack copyAt(Collection<ItemStack> items, int index) {
        return at(items, index).next().copy();
    }

    static ItemStack[] copyViewport(Collection<ItemStack> items, int first, int capacity) {
        if (first >= items.size()) return new ItemStack[0];
        ItemStack[] visible = new ItemStack[Math.min(capacity, items.size() - first)];
        Iterator<ItemStack> cursor = at(items, first);
        for (int i = 0; i < visible.length; i++) visible[i] = cursor.next().copy();
        return visible;
    }

    // Native category tabs can use ordered sets. Walk to the first visible entry once.
    private static Iterator<ItemStack> at(Collection<ItemStack> items, int first) {
        if (items instanceof List<ItemStack> list) return list.listIterator(first);
        Iterator<ItemStack> cursor = items.iterator();
        for (int i = 0; i < first; i++) cursor.next();
        return cursor;
    }
}
