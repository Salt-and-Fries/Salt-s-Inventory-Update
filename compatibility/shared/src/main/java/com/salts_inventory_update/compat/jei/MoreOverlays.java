package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSearchOverlay;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityLog;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Bridges More Overlays' JEI mode to the desktop's search field and real, clipped item slots. */
final class MoreOverlays implements RecipeBrowserSearchOverlay {
    private static final String BASE = "at.ridgo8.moreoverlays.";
    private static final long DOUBLE_CLICK_NANOS = 1_000_000_000L;
    private final Supplier<List<ItemStack>> filtered;
    private final Object renderer;
    private final Method enabled, toggle, matches;
    private final Option allowed, names, tooltips, limit, frame, shade, alpha;
    private final Map<Item, List<ItemStack>> byItem = new IdentityHashMap<>();
    private final Map<ItemStack, Match> results = new IdentityHashMap<>();
    private record Match(ItemStack snapshot, boolean found) { }
    private int border, tint, lifetime;
    private String previous;
    private String[] words = {};
    private boolean customNames, tooltipText, activated;
    private long lastClick;

    static @Nullable MoreOverlays open(Supplier<List<ItemStack>> filtered) {
        if (!DesktopEnvironment.isModLoaded("moreoverlays")) return null;
        try {
            return new MoreOverlays(filtered);
        } catch (ReflectiveOperationException | LinkageError failure) {
            CompatibilityLog.LOGGER.error("Unable to initialize optional integration moreoverlays", failure);
            return null;
        }
    }

    private MoreOverlays(Supplier<List<ItemStack>> filtered) throws ReflectiveOperationException {
        this.filtered = filtered;
        renderer = Class.forName(BASE + "itemsearch.GuiRenderer").getField("INSTANCE").get(null);
        enabled = renderer.getClass().getMethod("isEnabled");
        toggle = renderer.getClass().getMethod("toggleMode");
        matches = Class.forName(BASE + "itemsearch.ItemUtils").getMethod("ingredientMatches", Object.class, ItemStack.class);
        // Legacy Fabric uses generated config accessors. The latest Fabric releases also
        // expose ConfigSpec fields, but the generated accessors span every Fabric release.
        Object fabric = DesktopEnvironment.isModLoaded("neoforge") || DesktopEnvironment.isModLoaded("forge")
            ? null : Class.forName(BASE + "config.ConfigManager").getField("CONFIG").get(null);
        allowed = Option.bind(fabric, "search_enabled");
        names = Option.bind(fabric, "search_searchCustom");
        tooltips = Option.bind(fabric, "search_searchTooltip");
        limit = Option.bind(fabric, "search_maxResults");
        frame = Option.bind(fabric, "search_searchBoxColor");
        shade = Option.bind(fabric, "search_filteredSlotColor");
        alpha = Option.bind(fabric, "search_filteredSlotTransparancy");
    }

    @FunctionalInterface
    private interface Option {
        Object get() throws ReflectiveOperationException;

        static Option bind(Object fabric, String name) throws ReflectiveOperationException {
            if (fabric != null) {
                var read = fabric.getClass().getMethod(name);
                if (read.getReturnType().isPrimitive()) return () -> read.invoke(fabric);
                var color = read.getReturnType().getMethod("argb");
                return () -> color.invoke(read.invoke(fabric));
            }
            var value = Class.forName(BASE + "config.Config").getField(name).get(null);
            // NeoForge 1.24.2+ always checks the tooltip and name, leaving these two fields unbound.
            if (value == null && (name.equals("search_searchCustom") || name.equals("search_searchTooltip"))) return () -> true;
            var read = value.getClass().getMethod("get");
            return () -> read.invoke(value);
        }
    }

    @Override public void searchClicked() {
        long now = System.nanoTime();
        try {
            if (!(boolean) allowed.get()) return;
            if (lastClick != 0 && now - lastClick < DOUBLE_CLICK_NANOS) {
                toggle.invoke(renderer);
                activated = (boolean) enabled.invoke(renderer);
                lastClick = 0;
            } else lastClick = now;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot toggle the More Overlays search", failure);
        }
    }

    @Override public void tick(String query) {
        try {
            if (!(boolean) enabled.invoke(renderer) || !(boolean) allowed.get()) {
                if (border != 0) reset();
                return;
            }
            border = 0xff000000 | (int) frame.get();
            if (query.equals(previous) && --lifetime > 0) return;
            // JEI may revise the same query after a reload or a change to its ingredient list.
            // Index once per change with a bounded refresh, never a full ingredient scan per slot.
            byItem.clear();
            results.clear();
            previous = query;
            lifetime = 20;
            tint = 0;
            if (query.isBlank()) return;
            List<ItemStack> available = filtered.get();
            if (available.size() > (int) limit.get()) return;
            for (var stack : available) byItem.computeIfAbsent(stack.getItem(), key -> new ArrayList<>()).add(stack);
            customNames = (boolean) names.get();
            tooltipText = (boolean) tooltips.get();
            words = query.strip().toLowerCase(Locale.ROOT).split("\\s+");
            // Match GuiRenderer's truncation when packing float opacity into ARGB.
            int opacity = (int) (((Number) alpha.get()).floatValue() * 255F);
            tint = (int) shade.get() & 0xffffff | opacity << 24;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot refresh the More Overlays search", failure);
        }
    }

    @Override public int frameColor() { return border; }

    @Override public int slotColor(ItemStack stack) {
        if (tint == 0 || stack.isEmpty()) return tint;
        var match = results.get(stack);
        if (match == null || !ItemStack.matches(match.snapshot(), stack)) {
            match = new Match(stack.copy(), match(stack));
            if (results.size() >= 4096) results.clear();
            results.put(stack, match);
        }
        return match.found() ? 0 : tint;
    }

    private boolean match(ItemStack stack) {
        try {
            var candidates = byItem.get(stack.getItem());
            if (candidates != null) for (var candidate : candidates)
                if ((boolean) matches.invoke(null, candidate, stack)) return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot match a More Overlays ingredient", failure);
        }
        if (customNames && containsAll(stack.getHoverName().getString(), words)) return true;
        if (tooltipText) for (var line : Screen.getTooltipFromItem(Minecraft.getInstance(), stack))
            if (containsAll(line.getString(), words)) return true;
        return false;
    }

    static boolean containsAll(String line, String[] words) {
        var normalized = line.toLowerCase(Locale.ROOT);
        for (var word : words) if (!normalized.contains(word)) return false;
        return true;
    }

    private void reset() {
        previous = null;
        border = tint = 0;
        byItem.clear();
        results.clear();
    }

    @Override public void closed() {
        try {
            if (activated && (boolean) enabled.invoke(renderer)) toggle.invoke(renderer);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot close the More Overlays search", failure);
        } finally {
            activated = false;
            lastClick = 0;
            reset();
        }
    }
}
