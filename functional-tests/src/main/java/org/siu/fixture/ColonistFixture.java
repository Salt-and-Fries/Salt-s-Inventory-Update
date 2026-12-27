package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Build a small owned colony on the integrated server and use the same inventory
 * requests and crafting-module commands as the MineColonies client. */
public final class ColonistFixture {
    private static final String ROOT = "com.minecolonies.";
    private final boolean forge;
    private int citizenId;
    private String citizenName;
    private Object bakery;
    private int moduleId;

    public ColonistFixture(String minecraft) {
        forge = minecraft.equals("1.20.1");
    }

    public enum Route {
        BUILDING("building", "building_inv", null),
        CITIZEN("citizen", "citizen_inv", null),
        CRAFTING("crafting", "crafting_building", "LARGE_CRAFTING"),
        FURNACE("furnace", "crafting_furnace", "SMELTING"),
        BREWING("brewing", "crafting_brewingstand", "BREWING");

        public final String label, menu;
        final String recipe;

        Route(String name, String menu, String recipe) {
            this.label = "colony-" + name;
            this.menu = "minecolonies:" + menu;
            this.recipe = recipe;
        }
    }

    public void settle(ServerPlayer player, ServerLevel level, BlockPos origin, Function<String, Block> block) {
        try {
            player.getInventory().clearContent();
            player.getInventory().setItem(9, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WHEAT, 7));
            player.inventoryMenu.broadcastFullState();
            level.setBlockAndUpdate(origin, block.apply("minecolonies:blockhuttownhall").defaultBlockState());
            Object manager = manager();
            var colony = manager.getClass().getMethod("createColony", forge ? Level.class : ServerLevel.class,
                    BlockPos.class, Player.class, String.class, String.class)
                    .invoke(manager, level, origin, player, "Oak Valley", "Colonial");
            var buildings = read(colony, "getServerBuildingManager");
            register(buildings, level, origin);
            for (boolean brewer : new boolean[]{false, true}) {
                var site = brewer ? origin.west() : origin.east();
                level.setBlockAndUpdate(site, block.apply(brewer ? "minecolonies:blockhutalchemist"
                        : "minecolonies:blockhutbaker").defaultBlockState());
                var building = register(buildings, level, site);
                if (!brewer) bakery = building;
            }

            // CommandCitizenSpawnNew uses this same API with force=true.
            var citizens = read(colony, "getCitizenManager");
            var choices = new ArrayList<>(List.of(origin.south()));
            var data = citizens.getClass().getMethod("spawnOrCreateCivilian", type("api.colony.ICivilianData"),
                    Level.class, List.class, boolean.class).invoke(citizens, null, level, choices, true);
            var citizen = (Entity) ((Optional<?>) read(data, "getEntity")).orElseThrow();
            // Exercise an ordinary long name that would otherwise cross both
            // the portrait's equipment area and the adjacent storage cells.
            String name = "Florence Woodbridge";
            data.getClass().getMethod("setName", String.class).invoke(data, name);
            citizen.setCustomName(net.minecraft.network.chat.Component.literal(name));
            citizenId = citizen.getId();
            citizenName = (String) read(data, "getName");
            read(read(colony, "getPackageManager"), "sendColonyViewPackets");
            buildings.getClass().getMethod("sendPackets", Set.class, Set.class)
                    .invoke(buildings, Set.of(player), Set.of(player));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create the MineColonies settlement", failure);
        }
    }

    private static Object register(Object manager, ServerLevel level, BlockPos site) throws ReflectiveOperationException {
        var building = manager.getClass().getMethod("addNewBuilding", type("api.tileentities.AbstractTileEntityColonyBuilding"),
                Level.class).invoke(manager, level.getBlockEntity(site), level);
        // Bakery crafting and smelting unlock together at level three.
        building.getClass().getMethod("setBuildingLevel", int.class).invoke(building, 3);
        return building;
    }

    public boolean synced(Minecraft mc, BlockPos origin) {
        try {
            return citizenId > 0 && mc.level.getEntity(citizenId) != null
                    && view(mc, origin.east()) != null && view(mc, origin.west()) != null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the synchronized building views", failure);
        }
    }

    public void open(Minecraft mc, BlockPos origin, Route route) {
        try {
            var view = view(mc, route == Route.BREWING ? origin.west() : origin.east());
            if (route == Route.BUILDING) {
                view.getClass().getMethod("openGui", boolean.class).invoke(view, true);
                return;
            }
            if (route == Route.CITIZEN) {
                Object request = type("core.network.messages.server.colony.OpenInventoryMessage")
                        .getConstructor(type("api.colony.IColonyView"), String.class, int.class)
                        .newInstance(read(view, "getColony"), citizenName, citizenId);
                if (forge) {
                    var network = type("core.Network").getMethod("getNetwork").invoke(null);
                    network.getClass().getMethod("sendToServer", type("api.network.IMessage")).invoke(network, request);
                } else read(request, "sendToServer");
                return;
            }
            var moduleType = type("core.colony.buildings.moduleviews.CraftingModuleView");
            var kind = ((Supplier<?>) type("api.crafting.ModCraftingTypes").getField(route.recipe).get(null)).get();
            for (var module : (List<?>) read(view, "getAllModuleViews")) {
                if (moduleType.isInstance(module) && ((Set<?>) read(module, "getSupportedCraftingTypes")).contains(kind)) {
                    read(module, "openCraftingGUI");
                    return;
                }
            }
            throw new IllegalStateException("No building module for " + route.recipe);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open " + route.label, failure);
        }
    }

    public static boolean recipe(net.minecraft.world.inventory.AbstractContainerMenu menu) {
        for (int index = 1; index <= 3; index++) {
            var sample = menu.getSlot(index).getItem();
            if (!sample.is(net.minecraft.world.item.Items.WHEAT) || sample.getCount() != 1) return false;
        }
        return menu.getSlot(0).getItem().is(net.minecraft.world.item.Items.BREAD);
    }

    public static boolean taught(net.minecraft.world.inventory.AbstractContainerMenu menu,
            net.minecraft.world.item.Item output) {
        if (output == Items.GLASS) {
            var sample = menu.getSlot(0).getItem();
            return (sample.is(Items.SAND) || sample.is(Items.RED_SAND)) && menu.getSlot(1).getItem().is(output);
        }
        var input = output == Items.EMERALD_BLOCK ? Items.EMERALD : Items.WHEAT;
        for (int i = 1; i <= 9; i++) if (!menu.getSlot(i).getItem().is(input)) return false;
        return menu.getSlot(0).getItem().is(output);
    }

    // The bakery excludes ordinary bread and unrelated emerald recipes. A hay
    // bale is a valid wheat recipe and is absent from its initial recipe set.
    public static final String HAY = "minecraft:hay_block";

    private static boolean hay(Object recipe, net.minecraft.world.item.Item output) throws ReflectiveOperationException {
        if (!((net.minecraft.world.item.ItemStack) read(recipe, "getPrimaryOutput")).is(output)) return false;
        int wheat = 0;
        for (var ingredient : (List<?>) read(recipe, "getInput")) {
            if (!((net.minecraft.world.item.ItemStack) read(ingredient, "getItemStack")).is(Items.WHEAT)) return false;
            wheat += (int) read(ingredient, "getAmount");
        }
        return wheat == 9;
    }

    public boolean saved(ServerPlayer player, net.minecraft.world.inventory.AbstractContainerMenu menu,
                         net.minecraft.world.item.Item output, boolean expected) {
        try {
            if (!expected) moduleId = (int) read(menu, "getModuleId");
            var module = bakery.getClass().getMethod("getModule", int.class).invoke(bakery, moduleId);
            var known = (java.util.Map<?, ?>) read(read(manager(), "getRecipeManager"), "getRecipes");
            int matches = 0;
            for (var token : (List<?>) read(module, "getRecipes"))
                if (known.containsKey(token) && hay(known.get(token), output)) matches++;
            return matches == (expected ? 1 : 0) && player.getInventory().countItem(Items.WHEAT) == 7
                    && player.getInventory().countItem(output) == 0 && player.inventoryMenu.getCarried().isEmpty()
                    && menu.getCarried().isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the bakery's saved recipes", failure);
        }
    }

    public boolean syncedRecipe(Minecraft mc, BlockPos origin, net.minecraft.world.item.Item output) {
        try {
            var view = view(mc, origin.east());
            var module = view.getClass().getMethod("getModuleView", int.class).invoke(view, moduleId);
            int matches = 0;
            for (var recipe : (List<?>) read(module, "getRecipes")) if (hay(recipe, output)) matches++;
            return matches == 1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the synced bakery recipe list", failure);
        }
    }

    public static boolean tooltipOwner(Object expected) {
        try {
            return type("core.client.gui.containers.WindowCitizenInventory")
                    .getField("activeCitizenInventory").get(null) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect MineColonies tooltip context", failure);
        }
    }

    private static Object view(Minecraft mc, BlockPos site) throws ReflectiveOperationException {
        var manager = manager();
        return manager.getClass().getMethod("getBuildingView", ResourceKey.class, BlockPos.class)
                .invoke(manager, mc.level.dimension(), site);
    }

    private static Object manager() throws ReflectiveOperationException {
        return type("api.colony.IColonyManager").getMethod("getInstance").invoke(null);
    }

    private static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName(ROOT + name);
    }

    private static Object read(Object instance, String name) throws ReflectiveOperationException {
        return instance.getClass().getMethod(name).invoke(instance);
    }
}
