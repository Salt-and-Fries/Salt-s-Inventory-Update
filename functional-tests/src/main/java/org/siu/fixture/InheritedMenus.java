package org.siu.fixture;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;

/** Exercise the upstream block's menu on the server and its vanilla menu type on the client. */
public enum InheritedMenus {
    ASPEN("inherited-aspen", "biomeswevegone:aspen_crafting_table", "minecraft:crafting",
            "net.potionstudios.biomeswevegone.world.level.block.wood.WorkBenchContainer", 10, 1, 0),
    COPPER("inherited-copper", "everythingcopper:copper_anvil", "minecraft:anvil",
            "cy.jdkdigital.everythingcopper.inventory.CopperAnvilMenu", 3, 0, 2);

    public final String label, block, menu;
    public final int playerSlot, input, output;
    private final String owner;

    InheritedMenus(String label, String block, String menu, String owner, int playerSlot, int input, int output) {
        this.label = label;
        this.block = block;
        this.menu = menu;
        this.owner = owner;
        this.playerSlot = playerSlot;
        this.input = input;
        this.output = output;
    }

    public static InheritedMenus forLabel(String label) {
        if (ASPEN.label.equals(label)) return ASPEN;
        if (COPPER.label.equals(label)) return COPPER;
        throw new IllegalArgumentException(label);
    }

    public void place(ServerLevel level, BlockPos pos, ServerPlayer player, Block provider) {
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(this == ASPEN ? Items.OAK_LOG : Items.IRON_SWORD));
        player.inventoryMenu.broadcastFullState();
        player.giveExperienceLevels(10 - player.experienceLevel);
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, provider.defaultBlockState());
    }

    public boolean valid(ServerPlayer player, AbstractContainerMenu view) {
        return view.getClass().getName().equals(owner) && view.slots.size() == playerSlot + 36
                && view.stillValid(player) && !player.isCreative() && player.experienceLevel == 10
                && view.getSlot(playerSlot).getItem().is(this == ASPEN ? Items.OAK_LOG : Items.IRON_SWORD);
    }

    public boolean ready(ItemStack result) {
        return this == ASPEN ? result.is(Items.OAK_PLANKS) && result.getCount() == 4
                : result.is(Items.IRON_SWORD) && result.getCount() == 1 && result.getHoverName().getString().contains("x");
    }

    public boolean conserved(Player player, AbstractContainerMenu view) {
        if (!ready(player.getInventory().getItem(9)) || !player.inventoryMenu.getCarried().isEmpty()
                || !view.getCarried().isEmpty() || player.experienceLevel != (this == ASPEN ? 10 : 9)) return false;
        for (int i = 0; i < view.slots.size(); ++i)
            if (i != playerSlot && view.getSlot(i).hasItem()) return false;
        return true;
    }

    public static final String WEATHERING = "everythingcopper:weathering";
    public static final int WEATHERING_SLOT = 10;
    private static final String EXPOSED = "minecraft:exposed_copper";

    public static void seedWeathering(ServerPlayer player) {
        // The two Copper releases use individual item IDs. 26.3 groups the Java fields by oxidation state.
        var items = BuiltInRegistries.ITEM;
        var exposed = items.stream().filter(item -> EXPOSED.equals(String.valueOf(items.getKey(item)))).findFirst().orElseThrow();
        player.getInventory().setItem(WEATHERING_SLOT, new ItemStack(exposed));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean retained(Player player) {
        var sample = player.getInventory().getItem(WEATHERING_SLOT);
        return EXPOSED.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(sample.getItem())))
                && sample.getCount() == 1 && player.inventoryMenu.getCarried().isEmpty();
    }

    public static boolean weathering(Object recipe, Object layout) {
        try {
            var input = (ItemStack) recipe.getClass().getMethod("input").invoke(recipe);
            var output = (ItemStack) recipe.getClass().getMethod("output").invoke(recipe);
            if (!"minecraft:copper_block".equals(String.valueOf(BuiltInRegistries.ITEM.getKey(input.getItem())))
                    || !EXPOSED.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(output.getItem())))) return false;
            var slots = Class.forName("mezz.jei.api.gui.IRecipeLayoutDrawable").getMethod("getRecipeSlotsView").invoke(layout);
            var find = Class.forName("mezz.jei.api.gui.ingredient.IRecipeSlotsView").getMethod("findSlotByName", String.class);
            for (String name : List.of("input", "output", "water"))
                if (((Optional<?>) find.invoke(slots, name)).isEmpty()) return false;
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to read Everything is Copper's weathering layout", failure);
        }
    }

    public record Sign(String label, String block, String screen, String text, boolean hanging, boolean slotApi) {
        private static final String VANILLA = "net.minecraft.client.gui.screens.inventory.";
        private static final String CANVAS = "vectorwing.farmersdelight.client.gui.";

        public static List<Sign> aspen() {
            return wood("biomeswevegone", "aspen", false);
        }

        public static List<Sign> wood(String mod, String name, boolean slots) {
            // Hanging signs allow only 60 pixels per line.
            String text = name.length() > 8 ? "Cargo" : Character.toUpperCase(name.charAt(0)) + name.substring(1);
            String id = mod + ":" + name;
            // These suspended boards extend SignBlockEntity directly, so
            // Minecraft chooses its regular editor for both variants.
            String editor = switch (mod) {
                case "witchery", "stellaris", "occultism" -> "SignEditScreen";
                default -> "HangingSignEditScreen";
            };
            return List.of(
                    new Sign(name + "-sign", id + "_sign", VANILLA + "SignEditScreen", text, false, slots),
                    new Sign(name + "-hanging", id + "_hanging_sign", VANILLA + editor, text, true, slots));
        }

        public static List<Sign> canvas(String version) {
            boolean slots = version.equals("26.3");
            // Refabricated 26.2 onwards draws the dyed board inside vanilla's editors.
            boolean vanilla = slots || version.equals("26.2");
            return List.of(
                    new Sign("canvas-sign", "farmersdelight:red_canvas_sign",
                            vanilla ? VANILLA + "SignEditScreen" : CANVAS + "CanvasSignEditScreen", "Rice", false, slots),
                    new Sign("canvas-hanging", "farmersdelight:red_hanging_canvas_sign",
                            vanilla ? VANILLA + "HangingSignEditScreen" : CANVAS + "HangingCanvasSignEditScreen",
                            "Rice", true, slots));
        }

        public void place(ServerPlayer player, ServerLevel level, BlockPos origin, Block provider) {
            player.getInventory().clearContent();
            player.inventoryMenu.broadcastFullState();
            level.setBlockAndUpdate(origin.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(origin.above(), (hanging ? Blocks.STONE : Blocks.AIR).defaultBlockState());
            level.setBlockAndUpdate(origin, provider.defaultBlockState());
        }

        public boolean saved(Level level, BlockPos pos) {
            return level.getBlockEntity(pos) instanceof SignBlockEntity sign && saved(sign);
        }

        public boolean saved(SignBlockEntity sign) {
            try {
                String first = line(sign, true);
                String second = line(sign, false);
                return first.equals(text) && second.isEmpty() || second.equals(text) && first.isEmpty();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unable to inspect " + label, failure);
            }
        }

        private String line(SignBlockEntity sign, boolean front) throws ReflectiveOperationException {
            Object message;
            if (slotApi) {
                var side = Class.forName("net.minecraft.world.level.block.entity.SignTextSlot");
                var contents = SignBlockEntity.class.getMethod("getText", side)
                        .invoke(sign, side.getField(front ? "FRONT" : "BACK").get(null));
                message = ((List<?>) contents.getClass().getMethod("getMessages", boolean.class).invoke(contents, false)).get(0);
            } else {
                var contents = ObserverNames.method(SignBlockEntity.class, "getText", boolean.class).invoke(sign, front);
                message = ObserverNames.method(contents.getClass(), "getMessage", int.class, boolean.class).invoke(contents, 0, false);
            }
            return ((net.minecraft.network.chat.Component) message).getString();
        }
    }

    public static int spawnBoat(ServerPlayer player, ServerLevel level, BlockPos origin, String version) {
        String root = "net.potionstudios.biomeswevegone.world.";
        try {
            Entity boat;
            if (version.equals("1.21.11")) {
                // Each wood set now owns a unique vanilla entity type and chest boat item.
                Object wood = Class.forName(root + "level.block.wood.BWGWood").getField("ASPEN").get(null);
                var type = (Supplier<?>) wood.getClass().getMethod("chestBoat").invoke(wood);
                var item = (Supplier<?>) wood.getClass().getMethod("chestBoatItem").invoke(wood);
                boat = (Entity) Class.forName("net.minecraft.world.entity.vehicle.boat.ChestBoat")
                        .getConstructor(EntityType.class, Level.class, Supplier.class).newInstance(type.get(), level, item);
                if (boat.getType() != type.get()) throw new IllegalStateException("Wrong BWG chest boat entity");
            } else {
                var type = Class.forName(root + "entity.boats.BWGChestBoatEntity");
                var variant = Class.forName(root + "entity.boats.BWGBoatEntity$Type");
                var aspen = variant.getField("ASPEN").get(null);
                boat = (Entity) type.getConstructor(Level.class, double.class, double.class, double.class)
                        .newInstance(level, 0.0, 0.0, 0.0);
                type.getMethod("setVariant", variant).invoke(boat, aspen);
                if (type.getMethod("getModVariant").invoke(boat) != aspen)
                    throw new IllegalStateException("Wrong BWG chest boat variant");
            }
            return FireproofBoat.spawn(player, level, origin, boat);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to initialize the aspen chest boat", failure);
        }
    }
}
