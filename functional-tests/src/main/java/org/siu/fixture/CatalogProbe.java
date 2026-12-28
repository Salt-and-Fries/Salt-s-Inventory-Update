package org.siu.fixture;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Drive the original category and search for one of its entries using the same name in both clients. */
public final class CatalogProbe {
    public static final List<String> MACAW_MODS = List.of("mcwbridges", "mcwdoors", "mcwfences", "mcwholidays",
            "mcwlights", "mcwpaths", "mcwroofs", "mcwstairs", "mcwtrpdoors", "mcwwindows");

    public final String mod;
    public final String label;
    public final boolean searchableCategory;
    private final String tabId;
    private final String itemId;
    private CreativeModeTab tab;
    private String query;

    private CatalogProbe(String mod, String tab, String item, boolean searchableCategory) {
        this(mod, mod, tab, item, null, searchableCategory);
    }

    CatalogProbe(String label, String mod, String tab, String item, String query, boolean searchableCategory) {
        this.label = label;
        this.mod = mod;
        this.tabId = tab;
        this.itemId = item;
        this.query = query;
        this.searchableCategory = searchableCategory;
    }

    public static List<CatalogProbe> building(Map<String, ?> mods) {
        List<CatalogProbe> probes = new ArrayList<>();
        probes.add(new CatalogProbe("measurements", "minecraft:tools_and_utilities", "measurements:tape_measure", false));
        if (mods.containsKey("additional_lights"))
            probes.add(new CatalogProbe("additional_lights", null, "additional_lights:soul_wand", false));
        return probes;
    }

    public static List<CatalogProbe> macaw() {
        return MACAW_MODS.stream().map(mod -> new CatalogProbe(mod, null, null, false)).toList();
    }

    public static List<CatalogProbe> itemTabs(Map<String, ?> mods) {
        var probes = new ArrayList<CatalogProbe>();
        if (mods.containsKey("pamhc2crops")) {
            probes.add(item("pamhc2crops", "amaranthseeditem", "amaranth seed"));
            probes.add(item("pamhc2trees", "roastedacornitem", "roasted acorn"));
            probes.add(item("pamhc2foodcore", "caramelappleitem", "caramel apple"));
            probes.add(item("pamhc2foodextended", "applefritteritem", "apple fritter"));
        }
        if (mods.containsKey("geore")) probes.add(item("geore", "budding_diamond", "budding diamond geore"));
        if (mods.containsKey("xtonesreworked")) probes.add(item("xtonesreworked", "xtone_tile", "xtone tile"));
        if (mods.containsKey("chromacarvings"))
            probes.add(new CatalogProbe("chromacarvings", "chromacarvings", "minecraft:colored_blocks",
                    "chromacarvings:black_carved_pumpkin", "black carved pumpkin", false));
        if (mods.containsKey("shiny"))
            probes.add(new CatalogProbe("shiny", "minecraft:tools_and_utilities", null, false));
        if (mods.containsKey("trophymanager"))
            probes.add(new CatalogProbe("trophymanager", "trophymanager", "minecraft:op_blocks",
                    "trophymanager:trophy", mods.containsKey("shiny") ? "shiny allay" : "allay trophy", false));
        return probes;
    }

    private static CatalogProbe item(String mod, String item, String query) {
        return new CatalogProbe(mod, mod, null, mod + ":" + item, query, false);
    }

    public static List<CatalogProbe> glassWands(String version) {
        var wand = item("crystalix", "crystalix_wand", "crystalix wand");
        return version.equals("26.1.2") ? List.of(wand, item("luminax", "luminax_wand", "luminax wand")) : List.of(wand);
    }

    public static List<CatalogProbe> edgeLights(boolean fabric) {
        var edge = item("simplylight", "edge_light", "dynamic edge light (bottom)");
        return fabric ? List.of(edge) : List.of(edge, item("luminax", "black_luminax_block", "black luminax block"));
    }

    public static List<CatalogProbe> essences(String version) {
        // The NeoForge jars retain the old powder translation, but no longer register the item.
        var powders = version.equals("1.20.1") ? item("potionsmaster", "charcoal_powder", "charcoal powder")
                : item("potionsmaster", "activated_charcoal", "activated charcoal");
        if (version.equals("26.3")) return List.of(powders);
        return List.of(powders, item("mysticalagradditions", "insanium_essence", "insanium essence"),
                item("matc", "inferium_crystal", version.equals("1.20.1") ? "inferium infusion crystal" : "inferium crystal"),
                item("ironjetpacks", "basic_coil", "basic coil"));
    }

    public static List<CatalogProbe> minerals(String version) {
        var probes = new ArrayList<CatalogProbe>();
        probes.add(item("alltheores", "copper_ore_hammer", "copper ore hammer"));
        probes.add(item("allthemodium", "allthemodium_ingot", "allthemodium ingot"));
        probes.add(item("xycraft_world", "xychorium_gem_blue", "blue xychorium gem"));
        // On 26.1.2 Override contributes to World's decorative tab after World's own entries.
        String decorative = version.equals("26.1.2") ? "xycraft_world:tab_xycraft_world_decorative" : null;
        probes.add(new CatalogProbe("xycraft_override", "xycraft_override", decorative, "xycraft_override:bricks_blue",
                "blue bricks", false));
        if (!version.equals("1.20.1")) {
            String tab = version.equals("1.21.1") ? "functional_blocks" : "tools_and_utilities";
            probes.add(new CatalogProbe("camol", "camol", "minecraft:" + tab, "camol:solid_camo_item",
                    "shape retaining camo block", false));
        }
        return probes;
    }

    public static List<CatalogProbe> variants(Map<String, ?> mods) {
        return mods.containsKey("z_core")
                ? List.of(item("betterblockz", "amber_core_blockz_0", "amber core base"),
                        item("decorz", "cyber_light_black_cover", "black cyber light cover"))
                : List.of(item("betterblockz", "agon_blockz_0", "agon white"));
    }

    public static List<CatalogProbe> glass(boolean fabric) {
        if (fabric) return List.of(new CatalogProbe("glass-block", "glassential", null,
                "glassential:glass_dark_ethereal", "tinted ethereal glass", false));
        String tab = "glassential:glassential_tab";
        return List.of(new CatalogProbe("glass-block", "glassential", tab,
                        "glassential:colorable_glass", "colorable glass", false),
                new CatalogProbe("glass-brush", "glassential", tab,
                        "glassential:glass_painter", "glassential:glass_painter", false),
                new CatalogProbe("glass-decor", "glassential", tab + "_misc", null, null, false));
    }

    public static List<CatalogProbe> catalogItems(Map<String, ?> mods) {
        var probes = new ArrayList<CatalogProbe>();
        probes.add(new CatalogProbe("connectedglass", null, null, false));
        probes.add(new CatalogProbe("factory_blocks", "minecraft:building_blocks", null, false));
        probes.add(new CatalogProbe("laserbridges", "minecraft:redstone_blocks", null, false));
        if (mods.containsKey("wstweaks")) {
            probes.add(new CatalogProbe("wstweaks", "minecraft:combat", null, false));
            probes.add(new CatalogProbe("wstweaks-fragment", "wstweaks", "minecraft:ingredients",
                    "wstweaks:fragment", "wither skull fragment", false));
        }
        if (mods.containsKey("rangedpumps"))
            probes.add(new CatalogProbe("rangedpumps", "rangedpumps", null, "rangedpumps:pump", "rangedpumps:pump", false));
        if (mods.containsKey("allthecompressed"))
            probes.add(new CatalogProbe("allthecompressed", "allthecompressed", null,
                    "allthecompressed:acacia_log_1x", "acacia log 1x", false));
        if (mods.containsKey("repeatable_trial_vaults")) {
            probes.add(new CatalogProbe("trial-key", "minecraft", "minecraft:ingredients",
                    "minecraft:trial_key", "trial key", false));
            probes.add(new CatalogProbe("ominous-trial-key", "minecraft", "minecraft:ingredients",
                    "minecraft:ominous_trial_key", "ominous trial key", false));
        }
        // Search the tooltip independently of the common name, after all pickups.
        probes.add(new CatalogProbe("factory-subtype", "factory_blocks", "minecraft:building_blocks",
                "factory_blocks:factory", "dotted rusty plate", false));
        probes.add(new CatalogProbe("factory-tag", "factory_blocks", "minecraft:building_blocks",
                "factory_blocks:factory", "#factory_blocks:factory", false));
        return probes;
    }

    public static List<CatalogProbe> wires() {
        return List.of(
                new CatalogProbe("wire-coil", "immeng", "ae2:main", "immeng:wirecoil_me", "me wire coil", false),
                new CatalogProbe("wire-densecoil", "immeng", "ae2:main", "immeng:wirecoil_me_dense", "dense me wire coil", false),
                new CatalogProbe("wire-connector", "immeng", "ae2:main", "immeng:connector_me", "me connector", false),
                new CatalogProbe("wire-relay", "immeng", "ae2:main", "immeng:connector_me_relay", "me relay", false));
    }

    public static List<CatalogProbe> kinetic(boolean tubes) {
        var items = new ArrayList<>(List.of(
                new CatalogProbe("kinetic-rails", "bellsandwhistles", null,
                        "bellsandwhistles:andesite_grab_rails", null, false),
                new CatalogProbe("kinetic-beam", "copycats", "copycats:main",
                        "copycats:copycat_beam", "copycat beam", false),
                new CatalogProbe("kinetic-cog", "copycats", "copycats:functional",
                        "copycats:copycat_cogwheel", "copycat cogwheel", false),
                new CatalogProbe("kinetic-chisel", "rechiseledcreate", null,
                        "rechiseledcreate:mechanical_chisel", "mechanical chisel", false)));
        if (tubes) items.add(new CatalogProbe("kinetic-tube", "create_hypertube", null,
                "create_hypertube:hypertube", "hypertube block", false));
        return items;
    }

    public boolean searchOnly() { return label.equals("factory-subtype") || label.equals("factory-tag"); }

    public boolean sharedTab() {
        return tabId != null && (tabId.startsWith("minecraft:") || !tabId.startsWith(mod + ":"));
    }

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

    boolean matches(ItemStack stack) {
        return belongs(stack) && (itemId == null || itemId.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem()))));
    }

    private int resultIndex;

    public int resultIndex() { return resultIndex; }

    /** Names and tooltip text can match several entries, including blocks that mention the wand. */
    public boolean locate(java.util.function.IntFunction<ItemStack> result) {
        if (!mod.equals("immeng") && !label.equals("xycraft_world") && !label.equals("xycraft_override")
                && !label.equals("luminax") && !label.equals("crystalix")
                && !label.equals("mage-volume") && !label.equals("arcanist-volume") && !label.equals("glyph-scroll"))
            return found(result.apply(0));
        var visible = new ArrayList<String>();
        int selected = -1;
        for (int i = 0; i < 45; i++) {
            var stack = result.apply(i);
            if (stack.isEmpty()) break;
            visible.add(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            if (!found(stack)) continue;
            if (selected != -1) throw new IllegalStateException("Duplicate search entry for " + itemId);
            selected = i;
        }
        if (selected < 0) throw new IllegalStateException("Missing " + itemId + " among " + visible);
        resultIndex = selected;
        return true;
    }

    public boolean found(ItemStack stack) {
        return matches(stack) && (query().equals(itemId) || searchOnly() || name(stack).contains(query()));
    }

    private static String name(ItemStack stack) {
        return stack.getHoverName().getString().toLowerCase(Locale.ROOT);
    }
}
