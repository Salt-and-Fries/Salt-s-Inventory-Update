package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Real inventory subjects and their JEI plugin categories. */
public enum JeiTabs {
    PROFESSION(Items.COMPOSTER, false, "com.mrbysco.justenoughprofessions.jei.ProfessionCategory"),
    BREED(Items.WHEAT, "Breeding"),
    TAME(Items.BONE, "Taming"),
    TRUST(Items.COD, "Trusting"),
    TEMPER(Items.SUGAR, "Temper"),
    DUPLICATE(Items.AMETHYST_SHARD, "AllayDuplication"),
    TRANSFORM(Items.SHEARS, "Transformation"),
    BRUSH(Items.SUSPICIOUS_SAND, true, "cy.jdkdigital.jearchaeology.jei.BrushRecipeCategory"),
    SNIFF(Items.TORCHFLOWER_SEEDS, false, "cy.jdkdigital.jearchaeology.jei.SniffRecipeCategory"),
    TEMPLATE(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, true,
            "com.buuz135.smithingtemplateviewer.jei.JEISmithingViewerCategory"),
    ENDING(Items.CHORUS_FRUIT, false, "plus.dragons.createdragonsplus.integration.jei.category.FanEndingCategory"),
    FREEZING(Items.BLUE_ICE, false, "plus.dragons.createdragonsplus.integration.jei.category.FanFreezingCategory"),
    SANDING("create:polished_rose_quartz", false, "plus.dragons.createdragonsplus.integration.jei.category.FanSandingCategory"),
    DYEFAN("minecraft:red_wool", false, "plus.dragons.createdragonsplus.integration.jei.category.FanColoringCategory"),
    AUTODYE("minecraft:red_wool", false, "plus.dragons.createdragonsplus.integration.jei.category.AutomatedColoringCategory"),
    DISENCHANTING("create:experience_nugget", true, "plus.dragons.createenchantmentindustry.compat.jei.category.DisenchantingCategory"),
    GRINDING("create:experience_nugget", true, "plus.dragons.createenchantmentindustry.integration.jei.category.grinding.GrindingCategory"),
    PRINTING(Items.WRITTEN_BOOK, false, "plus.dragons.createenchantmentindustry.integration.jei.category.printing.PrintingCategory"),
    ATMCAP("allthemodium:allthemodium_capacitor", false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    SOURCEJAR("allthemodium:allthemodium_source_jar", false, "com.hollingsworth.arsnouveau.client.jei.EnchantingApparatusRecipeCategory"),
    SILENTPLATE("allthemodium:silent_allthemodium_plate", false, "mezz.jei.library.plugins.vanilla.anvil.SmithingRecipeCategory"),
    SAGDUST("allthemodium:allthemodium_dust", false, "com.enderio.enderio.compat.jei_machines_to_merge.category.SagMillCategory"),
    PULVERDUST("allthemodium:allthemodium_dust", false, "me.jddev0.ep.integration.jei.PulverizerCategory"),
    ARCANEALLOY("allthemodium:alloyed_arcane_stone", false, "com.leclowndu93150.thaumaturge.compat.jei.category.ArcaneWorkbenchCategory"),
    GEARCAST("productivemetalworks:casting_table", true, "cy.jdkdigital.sgearmetalworks.integration.jei.SilentGearCastingRecipeCategory"),
    PARTCAST("productivemetalworks:casting_table", true, "cy.jdkdigital.hephaestusmetalworks.integration.jei.PartCastingRecipeCategory"),
    COIL("immeng:wirecoil_me", false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    DENSECOIL("immeng:wirecoil_me_dense", false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    CONNECTOR("immeng:connector_me", false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    RELAY("immeng:connector_me_relay", false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    PAXEL("mekanismtools:osmium_paxel", false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    REPAIR("mekanismtools:osmium_paxel", true, "mezz.jei.library.plugins.vanilla.anvil.AnvilRecipeCategory"),
    CHISELING("rechiseledcreate:mechanical_chisel", true,
            "com.supermartijn642.rechiseled.compat.jei.ChiselingRecipeCategory"),
    ROLLING("createaddition:copper_wire", false, "com.mrh0.createaddition.compat.jei.RollingMillCategory"),
    CHARGING(Items.BOOK, true, "com.mrh0.createaddition.compat.jei.ChargingCategory"),
    BURNING("create:blaze_burner", true, "com.mrh0.createaddition.compat.jei.LiquidBurningCategory"),
    TIDE(Items.BRAIN_CORAL_BLOCK, false, "net.davio.create_aquatic_ambitions.compat.jei.category.FanChannelingCategory"),
    CHANNELING(Items.BRAIN_CORAL_BLOCK, false, "net.davio.aquaticambitions.compat.jei.category.FanChannelingCategory"),
    REVIVAL(Items.BRAIN_CORAL_BLOCK, false, "net.davio.aquaticambitions.compat.JEI.category.FanChannelingCategory"),
    SOURCELINK("starbunclemania:fluid_sourcelink", true, "alexthw.starbunclemania.jei.FluidLinkRecipeCategory"),
    ELEMANCY("ars_elemancy:cinder_boots", false, "com.alexthw.sauce.common.recipe.jei.ElementalUpgradeRecipeCategory"),
    CUTTING(Items.BEEF, true, "dev.qther.ars_unification.client.jei.CutRecipeCategory"),
    FLATTEN(Items.GOLD_INGOT, true, "dev.qther.ars_unification.client.jei.PressRecipeCategory"),
    CAMPFIRE(Items.CAMPFIRE, true, "mezz.jei.library.plugins.vanilla.cooking.CampfireCookingCategory"),
    TAP(Items.CRYING_OBSIDIAN, true, "cy.jdkdigital.treetap.compat.jei.TapExtractRecipeCategory"),
    COBBLE(Items.COBBLESTONE, false, "cy.jdkdigital.cobblegengalore.compat.jei.BlockGenRecipeCategory"),
    SCUTE("minecraft:armadillo_scute", true, "mezz.jei.library.plugins.jei.info.IngredientInfoRecipeCategory"),
    SPAWNER(Items.CAMPFIRE, true, "dev.shadowsoffire.apothic_spawners.compat.SpawnerCategory"),
    MUD("World", Items.MUD, false),
    CONVERT("BlockConversion", Items.GLASS, false),
    INTERACT("minecraft:lime_dye", false, "com.benbenlaw.inworldrecipes.integration.jei.BlockInteractionRecipeCategory"),
    IMMERSION("DropItemInFluid", Items.BRICK, false),
    LIQUID("DropItemInFluidConvertsFluid", Items.MAGMA_CREAM, true),
    LIGHTNING("Lightning", Items.AMETHYST_SHARD, false),
    TRANSMUTE("RightClickOnBlockTransformsBlock", Items.GRANITE, false),
    GRIND("RightClickOnBlockTransformsItem", Items.FLINT, false),
    ENTITY("RightClickOnEntityTransformsItem", Items.STRING, false),
    TANK("dynamic_tank", "DynamicTank"),
    MATRIX("induction_casing", "Matrix"),
    BOILER("boiler_casing", "Boiler"),
    EVAPORATION("thermal_evaporation_controller", "EvaporationPlant"),
    SPS("sps_casing", "SPS"),
    LASERS("laser", "Lasers"),
    TURBINE("mekanismgenerators:turbine_casing", "Turbine"),
    FISSION("mekanismgenerators:fission_reactor_casing", "FissionReactor"),
    FUSION("mekanismgenerators:fusion_reactor_controller", "FusionReactor"),
    LOOT(Items.ROTTEN_FLESH, false, "cy.jdkdigital.jeistuff.jei.LootCategory"),
    TRADE(Items.EMERALD, false, "cy.jdkdigital.jeistuff.jei.TradeCategory"),
    FIREWORK(Items.PAPER, true, "cy.jdkdigital.jeistuff.jei.FireworkCategory"),
    FLUID(Items.OBSIDIAN, false, "cy.jdkdigital.jeistuff.jei.FluidInteractionCategory"),
    ORE(Items.DIAMOND_ORE, false, "cy.jdkdigital.jeistuff.jei.OreCategory"),
    UNIFIED(Items.DIAMOND_HORSE_ARMOR, false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    CRAFT(Items.CRAFTING_TABLE, false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    SHARE(Items.CRAFTING_TABLE, false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory");

    public final String label;
    public final String item;
    public final String owner;
    private final boolean uses;

    JeiTabs(String category, Item item, boolean uses) {
        this(item, uses, "com.benbenlaw.inworldrecipes.integration.jei." + category + "RecipeCategory");
    }

    JeiTabs(Item item, String category) {
        this(item, true, "com.christofmeg.justenoughbreeding.jei." + category + "Category");
    }

    JeiTabs(Item item, boolean uses, String owner) {
        this(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString(), uses, owner);
    }

    JeiTabs(String item, boolean uses, String owner) {
        this.item = item;
        this.uses = uses;
        this.owner = owner;
        label = "tabs-" + name().toLowerCase(Locale.ROOT);
    }

    JeiTabs(String item, String category) {
        this(item.contains(":") ? item : "mekanism:" + item, true,
                "giselle.jei_mekanism_multiblocks.client.jei.category." + category + "Category");
    }

    public static boolean handles(String scenario) {
        return switch (scenario) {
            case "jeitabs", "jeistuff", "worldtabs", "harvesttabs", "glyphtabs", "dragonworks", "dragonpack",
                    "milltabs", "kinetic", "tidetabs", "mekgear", "mekgearpack", "mekplans", "casting",
                    "castingpack", "mewires", "packlinks", "unified", "unifiedpack" -> true;
            default -> false;
        };
    }

    public static List<JeiTabs> pages(Map<String, ?> mods, String version) {
        if (mods.containsKey("atmcompat"))
            return version.equals("1.21.1") ? List.of(ATMCAP, SOURCEJAR)
                    : List.of(ATMCAP, SILENTPLATE, SAGDUST, PULVERDUST, ARCANEALLOY);
        if (mods.containsKey("immeng")) return List.of(COIL, DENSECOIL, CONNECTOR, RELAY);
        if (mods.containsKey("sgearmetalworks"))
            return mods.containsKey("hephaestusmetalworks") ? List.of(GEARCAST, PARTCAST) : List.of(GEARCAST);
        if (mods.containsKey("create_dragons_plus")) {
            var pages = new ArrayList<>(List.of(ENDING, FREEZING, SANDING, DYEFAN, AUTODYE));
            pages.addAll(mods.containsKey("forge") ? List.of(DISENCHANTING) : List.of(GRINDING, PRINTING));
            return pages;
        }
        if (mods.containsKey("mekanismtools")) return List.of(PAXEL, REPAIR);
        if (mods.containsKey("rechiseledcreate")) return List.of(CHISELING);
        if (mods.containsKey("createaddition")) {
            var pages = new ArrayList<>(List.of(ROLLING, CHARGING, BURNING));
            if (mods.containsKey("create_aquatic_ambitions"))
                pages.add(version.equals("1.20.1") ? CHANNELING : REVIVAL);
            return pages;
        }
        if (mods.containsKey("create_aquatic_ambitions")) return List.of(TIDE);
        if (mods.containsKey("starbunclemania"))
            return mods.containsKey("ars_unification") ? List.of(SOURCELINK, CUTTING, FLATTEN, ELEMANCY) : List.of(SOURCELINK);
        if (mods.containsKey("treetap") || mods.containsKey("cobblegengalore")) {
            var pages = new ArrayList<JeiTabs>();
            pages.add(CAMPFIRE);
            if (mods.containsKey("treetap")) pages.add(TAP);
            if (mods.containsKey("cobblegengalore")) pages.add(COBBLE);
            if (mods.containsKey("hardenedarmadillos")) pages.add(SCUTE);
            return pages;
        }
        if (mods.containsKey("inworldrecipes"))
            return version.equals("1.21.1")
                    ? List.of(SPAWNER, CONVERT, INTERACT, IMMERSION, LIQUID, LIGHTNING, TRANSMUTE, GRIND, ENTITY)
                    : List.of(SPAWNER, MUD);
        if (mods.containsKey("jei_mekanism_multiblocks"))
            return List.of(TANK, MATRIX, BOILER, EVAPORATION, SPS, LASERS, TURBINE, FISSION, FUSION);
        if (mods.containsKey("jeistuff")) return List.of(LOOT, TRADE, FIREWORK, FLUID, ORE);
        if (mods.containsKey("almostunified")) return List.of(UNIFIED);
        var pages = new ArrayList<>(List.of(PROFESSION, BREED, TAME, TRUST, TEMPER, DUPLICATE, TRANSFORM));
        if (mods.containsKey("jearchaeology")) pages.addAll(List.of(BRUSH, SNIFF));
        if (mods.containsKey("smithingtemplateviewer")) pages.add(TEMPLATE);
        if (mods.containsKey("justenoughrecipesharing")) pages.add(SHARE);
        return pages;
    }

    public void lookup() {
        int key = uses ? InputConstants.KEY_U : InputConstants.KEY_R;
        try {
            try { HostedInput.hold(key, true); }
            finally { HostedInput.hold(key, false); }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not send JEI lookup for " + label, error);
        }
    }

    public void hover(HostedSteps steps, String version, Supplier<Object> layout,
                      Supplier<Screen> screen, BiConsumer<Integer, Integer> pointer, Consumer<String> capture) {
        if (this == TANK) {
            new MekPlanner(version, layout, screen).schedule(steps, capture);
            return;
        }
        if (this != UNIFIED) {
            // Hover the source, result or rich info field in the plugin's own layout.
            record Point(int x, int y) {}
            Point target = switch (this) {
                case GRINDING -> new Point(35, 40);
                case PRINTING -> new Point(35, 59);
                case DISENCHANTING -> new Point(35, 33);
                case AUTODYE -> new Point(35, 57);
                case DYEFAN, ENDING, FREEZING, SANDING -> new Point(29, 56);
                case GEARCAST, PARTCAST -> new Point(34, 34);
                case SOURCEJAR -> new Point(94, 18);
                case SILENTPLATE -> new Point(99, 14);
                case SAGDUST -> new Point(40, 9);
                case PULVERDUST -> new Point(9, 13);
                case ARCANEALLOY -> new Point(81, 15);
                case ATMCAP, COIL, DENSECOIL, CONNECTOR, RELAY, PAXEL -> new Point(102, 27);
                case REPAIR -> new Point(9, 9);
                case CHISELING -> new Point(13, 36);
                case ROLLING, CHARGING -> new Point(23, 17);
                case BURNING -> new Point(39, 11);
                case TIDE, CHANNELING, REVIVAL -> new Point(29, 56);
                case ELEMANCY -> new Point(98, 18);
                case SOURCELINK, CUTTING, FLATTEN -> new Point(14, 13);
                case CAMPFIRE -> new Point(9, 9);
                case TAP -> new Point(26, 35);
                case COBBLE -> new Point(63, 35);
                case SCUTE -> new Point(85, 9);
                case SPAWNER -> new Point(19, 19);
                case MUD -> new Point(107, 10);
                case CONVERT -> new Point(48, 10);
                case INTERACT, IMMERSION, LIQUID, LIGHTNING, TRANSMUTE, GRIND, ENTITY -> new Point(12, 10);
                case LOOT -> new Point(9, 22);
                case TRADE -> new Point(138, 28);
                case FIREWORK -> new Point(95, 20);
                case FLUID -> new Point(14, 28);
                case ORE -> new Point(9, 20);
                default -> null;
            };
            if (target == null) return;
            steps.add(label + "-tip", () -> {
                var area = WorkshopFixture.read(layout.get(), "getRect");
                pointer.accept((int) WorkshopFixture.read(area, "getX") + target.x(),
                        (int) WorkshopFixture.read(area, "getY") + target.y());
            }, () -> true, () -> capture.accept(label + "-tip"), 10);
            return;
        }
        steps.add("tabs-unified-badge", () -> {
            var row = layout.get();
            var area = WorkshopFixture.read(row, "getRect");
            var category = WorkshopFixture.read(row, "getRecipeCategory");
            var recipe = WorkshopFixture.read(row, "getRecipe");
            try {
                String path = version.equals("1.20.1") ? "compat." : "compat.viewer.";
                var decorator = Class.forName("com.almostreliable.unified." + path + "AlmostJEI$Decorator");
                var resolve = decorator.getDeclaredMethod("resolveLink",
                        Class.forName("mezz.jei.api.recipe.category.IRecipeCategory"), Object.class);
                resolve.setAccessible(true);
                var link = resolve.invoke(null, category, recipe);
                if (link == null || !(boolean) WorkshopFixture.read(link, "isDuplicate")
                        || !WorkshopFixture.read(link, "id").toString().matches("siu_(copper|silver):armor"))
                    throw new IllegalStateException("Missing duplicate on " + recipe + " link=" + link);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect Almost Unified's recipe link", failure);
            }
            // The ten-pixel icon straddles the bottom right corner. Its centre is in the border.
            pointer.accept((int) WorkshopFixture.read(area, "getX") + (int) WorkshopFixture.read(area, "getWidth") + 3,
                    (int) WorkshopFixture.read(area, "getY") + (int) WorkshopFixture.read(area, "getHeight") + 3);
        }, () -> true, () -> capture.accept("tabs-unified-badge"), 10);
        steps.add("tabs-unified-away", () -> pointer.accept(12, 12),
                () -> true, () -> capture.accept("tabs-unified-away"), 6);
    }

    public void controls(HostedSteps steps, Supplier<Object> layout, BiConsumer<Integer, Integer> click,
                         Consumer<String> capture) {
        if (this == BREED) new BreedingControls().schedule(steps, layout, click, capture);
        if (this != TEMPLATE) return;

        int[] expected = new int[5];
        steps.add("tabs-trim-start", () -> {
            var recipe = WorkshopFixture.read(layout.get(), "getRecipe");
            System.arraycopy(selection(recipe), 0, expected, 0, expected.length);
        }, () -> true, () -> {}, 2);
        // The publisher registers a left/right pair per equipment slot, then the trim material.
        for (int direction : new int[] {1, -1}) for (int row = 0; row < expected.length; row++) {
            int index = row;
            String name = "tabs-trim-" + index + (direction == 1 ? "-next" : "-back");
            steps.add(name, () -> {
                var current = layout.get();
                var handlers = (List<?>) WorkshopFixture.member(WorkshopFixture.read(current, "getInputHandler"), "inputHandlers");
                var buttons = handlers.stream().filter(h -> h.getClass().getName().equals(owner + "$ClickHandler")).toList();
                if (buttons.size() != 10) throw new IllegalStateException("Unexpected trim controls " + buttons);
                Object button = buttons.get(index * 2 + (direction == 1 ? 1 : 0));
                var area = (net.minecraft.client.gui.navigation.ScreenRectangle) WorkshopFixture.member(button, "area");
                Object origin = WorkshopFixture.read(current, "getRect");
                expected[index] += direction;
                click.accept((int) WorkshopFixture.read(origin, "getX") + area.left() + area.width() / 2,
                        (int) WorkshopFixture.read(origin, "getY") + area.top() + area.height() / 2);
            }, () -> java.util.Arrays.equals(expected, selection(WorkshopFixture.read(layout.get(), "getRecipe"))), () -> {
                if (index == 4 && direction == 1) capture.accept("tabs-trimmed");
            }, 6);
        }
    }

    private static int[] selection(Object recipe) {
        var selected = java.util.Arrays.copyOf((int[]) WorkshopFixture.read(recipe, "getArmorIndex"), 5);
        selected[4] = (int) WorkshopFixture.read(recipe, "getColorIndex");
        return selected;
    }

    /** Follow the card through the chat mouse handler and JEI's ordinary return path. */
    public static void chat(HostedSteps steps, String version, Supplier<Screen> screen, Consumer<String> capture) {
        steps.add("tabs-chat", () -> PackChat.open(Minecraft.getInstance()),
                () -> screen.get() instanceof ChatScreen && inChat(), () -> {}, 6);
        steps.add("tabs-received", () -> {
            var mc = Minecraft.getInstance();
            var targets = chatEntries();
            if (targets.size() != 1) throw new IllegalStateException("Expected one shared recipe hit target");
            var rect = WorkshopFixture.member(targets.get(0), "rect");
            double scale = mc.options.chatScale().get();
            double x = (int) WorkshopFixture.read(rect, "getX") + (int) WorkshopFixture.read(rect, "getWidth") / 2.;
            double y = (int) WorkshopFixture.read(rect, "getY") + (int) WorkshopFixture.read(rect, "getHeight") / 2.;
            HostedInput.clickWindow(mc, version, (x + 4) * scale, y * scale);
        }, () -> JeiLookup.selected(screen.get(), SHARE.owner), () -> {
            var layouts = WorkshopFixture.member(screen.get(), "layouts");
            var rows = (List<?>) WorkshopFixture.member(layouts, "recipeLayoutsWithButtons");
            if (rows.size() != 1) throw new IllegalStateException("Expected only the shared crafting recipe");
            var layout = WorkshopFixture.member(rows.get(0), "recipeLayout");
            if (!WorkshopFixture.read(layout, "getRecipe").equals(WorkshopFixture.read(drawables().values().iterator().next(), "recipe")))
                throw new IllegalStateException("Opened a different recipe than the server sent");
            capture.accept("tabs-received");
        }, 10);
        steps.add("tabs-chat-return", () -> screen.get().onClose(), () -> screen.get() instanceof ChatScreen,
                () -> {}, 4);
        steps.add("tabs-chat-close", () -> screen.get().onClose(),
                () -> screen.get() == null && shared() == 1 && inChat(), () -> {}, 4);
    }

    public static boolean inChat() {
        return !chatEntries().isEmpty();
    }

    private static List<?> chatEntries() {
        try {
            var type = Class.forName("com.ultramega.justenoughrecipesharing.client.ClientChatRecipeInteraction");
            var field = type.getDeclaredField("ENTRIES");
            field.setAccessible(true);
            return (List<?>) field.get(null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect shared recipe hit targets", error);
        }
    }

    /** The publisher stores a drawable only after the server broadcasts a decodable recipe back. */
    public static int shared() {
        var received = drawables();
        for (Object entry : received.values()) {
            if (!SHARE.owner.equals(WorkshopFixture.read(entry, "category").getClass().getName()))
                throw new IllegalStateException("Wrong shared recipe category");
        }
        return received.size();
    }

    private static Map<?, ?> drawables() {
        try {
            var type = Class.forName("com.ultramega.justenoughrecipesharing.client.ClientRecipeShareManager");
            var field = type.getDeclaredField("DRAWABLES");
            field.setAccessible(true);
            return (Map<?, ?>) field.get(null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect shared recipes", error);
        }
    }
}
