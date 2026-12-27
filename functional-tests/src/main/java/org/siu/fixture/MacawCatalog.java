package org.siu.fixture;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Drive the original category and search for one of its entries using the same name in both clients. */
public final class MacawCatalog {
    public static final List<String> MODS = List.of("mcwbridges", "mcwdoors", "mcwfences", "mcwholidays",
            "mcwlights", "mcwpaths", "mcwroofs", "mcwstairs", "mcwtrpdoors", "mcwwindows");

    private final String mod;
    private CreativeModeTab tab;
    private String query;

    public MacawCatalog(String mod) { this.mod = mod; }

    public CreativeModeTab category() {
        if (tab == null) {
            tab = BuiltInRegistries.CREATIVE_MODE_TAB.stream()
                    .filter(t -> t.getType() == CreativeModeTab.Type.CATEGORY)
                    .filter(t -> t.getDisplayItems().stream().anyMatch(this::belongs))
                    .max(Comparator.comparingLong(t -> t.getDisplayItems().stream().filter(this::belongs).count()))
                    .orElseThrow(() -> new IllegalStateException("No displayed category for " + mod));
        }
        return tab;
    }

    public String id() { return String.valueOf(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(category())); }

    public boolean belongs(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(mod);
    }

    public String query() {
        if (query == null) {
            query = category().getDisplayItems().stream().filter(this::belongs)
                    .map(MacawCatalog::name).filter(label -> label.matches("[a-z ]{6,30}"))
                    .sorted(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()))
                    .findFirst().orElseThrow(() -> new IllegalStateException("No named item for " + mod));
        }
        return query;
    }

    public boolean found(ItemStack stack) { return belongs(stack) && name(stack).contains(query()); }

    private static String name(ItemStack stack) {
        return stack.getHoverName().getString().toLowerCase(Locale.ROOT);
    }
}
