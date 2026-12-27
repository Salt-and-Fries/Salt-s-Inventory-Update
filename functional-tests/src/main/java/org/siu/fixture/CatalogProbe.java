package org.siu.fixture;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Drive the original category and search for one of its entries using the same name in both clients. */
public final class CatalogProbe {
    public static final List<String> MACAW_MODS = List.of("mcwbridges", "mcwdoors", "mcwfences", "mcwholidays",
            "mcwlights", "mcwpaths", "mcwroofs", "mcwstairs", "mcwtrpdoors", "mcwwindows");

    public final String mod;
    public final boolean searchableCategory;
    private final String tabId;
    private final String itemId;
    private CreativeModeTab tab;
    private String query;

    private CatalogProbe(String mod, String tab, String item, boolean searchableCategory) {
        this.mod = mod;
        this.tabId = tab;
        this.itemId = item;
        this.searchableCategory = searchableCategory;
    }

    public static List<CatalogProbe> macaw() {
        return MACAW_MODS.stream().map(mod -> new CatalogProbe(mod, null, null, false)).toList();
    }

    public static List<CatalogProbe> catalogItems() {
        return List.of(new CatalogProbe("connectedglass", null, null, false),
                new CatalogProbe("factory_blocks", "minecraft:building_blocks", null, false),
                new CatalogProbe("laserbridges", "minecraft:redstone_blocks", null, false));
    }

    public boolean sharedTab() { return tabId != null && tabId.startsWith("minecraft:"); }

    public boolean first(ItemStack stack) {
        return sharedTab() ? stack.is(category().getDisplayItems().iterator().next().getItem()) : belongs(stack);
    }

    public static List<CatalogProbe> vessels(String version, boolean fabric) {
        boolean classic = CreativeInput.classic(version);
        var baobab = new CatalogProbe("regions_unexplored",
            "regions_unexplored:" + (version.equals("1.20.1") && !fabric ? "ru_main" : "main"),
            "regions_unexplored:baobab_chest_boat", classic && !fabric);
        if (!classic) return List.of(baobab);
        var echo = new CatalogProbe("deeperdarker", "deeperdarker:" + (fabric ? "deeper_and_darker" : "deeper_darker"),
            "deeperdarker:echo_chest_boat", false);
        return List.of(echo, baobab);
    }

    public CreativeModeTab category() {
        if (tab == null) {
            tab = tabId != null ? CreativeCategoriesFixture.tab(tabId) : BuiltInRegistries.CREATIVE_MODE_TAB.stream()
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
            query = category().getDisplayItems().stream().filter(this::matches)
                    .map(CatalogProbe::name).filter(label -> label.matches("[a-z ]{6,30}"))
                    .sorted(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()))
                    .findFirst().orElseThrow(() -> new IllegalStateException("No named item for " + mod));
        }
        return query;
    }

    private boolean matches(ItemStack stack) {
        return belongs(stack) && (itemId == null || itemId.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem()))));
    }

    public boolean found(ItemStack stack) { return matches(stack) && name(stack).contains(query()); }

    private static String name(ItemStack stack) {
        return stack.getHoverName().getString().toLowerCase(Locale.ROOT);
    }
}
