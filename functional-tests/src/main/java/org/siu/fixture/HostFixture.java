package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The same workstation contents, progress and balances in the publisher and desktop runs. */
public enum HostFixture {
    NOTICE("supp-notice_board", 0, "minecraft:writable_book", new Input(0, "minecraft:writable_book")),
    RICE("rice", 8, "farmersdelight:cooked_rice", new Input(0, "farmersdelight:rice"),
        new Input(7, "minecraft:bowl")),
    BREWER("cold", 2, "minecraft:splash_potion", new Input(2, "minecraft:potion"),
        new Input(3, "minecraft:gunpowder"), new Input(4, "minecraft:snowball")),
    TOTEM("totem", 3, "undergarden:denizen_totem", new Input(0, "undergarden:ancient_root"),
        new Input(2, "undergarden:rogdorium")),
    INFUSER("infuser", 3, "minecraft:iron_helmet", new Input(0, "minecraft:iron_helmet"),
        new Input(2, "undergarden:rogdorium")),
    CHEESE("cheese", 3, "herbsandharvest:aged_cheddar", new Input(1, "herbsandharvest:raw_cheddar")),
    POT("pot", 1, "minecraft:carrot", new Input(0, "minecraft:dirt"), new Input(1, "minecraft:carrot")),
    INFERIUM("inferium", 1, "mysticalagriculture:inferium_seeds",
        new Input(0, "mysticalagriculture:inferium_farmland"), new Input(1, "mysticalagriculture:inferium_seeds")),
    OAK("oak", -1, "minecraft:oak_log", new Input(0, "minecraft:dirt"), new Input(1, "minecraft:oak_sapling")),
    HOPPER("hopper", -1, "minecraft:carrot", new Input(0, "minecraft:dirt"), new Input(1, "minecraft:carrot"));

    public record Input(int slot, String id) {}

    public final String label;
    private final String result;
    public final List<Input> inputs;
    private final int output;

    HostFixture(String name, int output, String result, Input... inputs) {
        this.label = "host-" + name;
        this.output = output;
        this.result = result;
        this.inputs = List.of(inputs);
    }

    public static void preparePantry(ServerPlayer player, Level level, BlockPos pos, String blockId) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        // Heat the pot from below. The sack also needs a solid support to prevent it falling.
        var support = blockId.equals("farmersdelight:cooking_pot")
                ? net.minecraft.world.level.block.Blocks.CAMPFIRE : net.minecraft.world.level.block.Blocks.STONE;
        level.setBlockAndUpdate(pos.below(), support.defaultBlockState());
    }

    public static HostFixture route(String label) {
        for (var fixture : values()) if (fixture.label.equals(label)) return fixture;
        return null;
    }

    public boolean hopper() {
        return this == HOPPER || this == OAK;
    }

    public int output(AbstractContainerMenu menu) {
        return hopper() ? menu.slots.size() - 36 - 12 : output;
    }

    public void seed(ServerPlayer player, Function<String, Item> items, String version, java.util.function.Consumer<String> command) {
        player.getInventory().clearContent();
        for (int i = 0; i < inputs.size(); i++) {
            var stack = new ItemStack(items.apply(inputs.get(i).id()));
            if (this == INFUSER && i == 0) stack.setDamageValue(7);
            player.getInventory().setItem(12 + i, stack);
        }
        if (this == NOTICE) {
            String pages = "{pages:['SIU notice']}";
            String data = version.equals("1.20.1") ? pages : "[minecraft:writable_book_content=" + pages + "]";
            command.accept("item replace entity @a inventory.3 with minecraft:writable_book" + data);
        }
        if (this == BREWER) {
            player.getInventory().setItem(STAND_SLOT, new ItemStack(items.apply(STAND)));
            command.accept("item replace entity @a inventory.3 with minecraft:potion[minecraft:potion_contents={potion:'minecraft:water'}]");
        }
        player.containerMenu.broadcastFullState();
    }

    public boolean ready(Player player, Function<String, Item> items) {
        for (int i = 0; i < inputs.size(); i++) {
            var stack = player.getInventory().getItem(12 + i);
            if (!stack.is(items.apply(inputs.get(i).id())) || stack.getCount() != 1) return false;
        }
        if (this == NOTICE) return written(player.getInventory().getItem(12));
        if (this == BREWER) return player.getInventory().getItem(STAND_SLOT).is(items.apply(STAND));
        return this != INFUSER || player.getInventory().getItem(12).getDamageValue() == 7;
    }

    public static final int STAND_SLOT = 15;
    private static final String STAND = "auroral:cold_brewing_stand";

    public boolean tooltip(net.minecraft.client.Minecraft mc, String version) {
        var stack = mc.player.getInventory().getItem(STAND_SLOT);
        var lines = net.minecraft.client.gui.screens.Screen.getTooltipFromItem(mc, stack);
        if (lines.isEmpty() || !lines.get(0).getString().equals(stack.getHoverName().getString())) return false;
        // The 1.0.4 release predates the translated TooltipEventHandler.
        if (version.equals("1.21.11")) return true;
        String key = "tooltip.auroral.cold_brewing_stand.no_nether";
        String detail = net.minecraft.network.chat.Component.translatable(key).getString();
        return !key.equals(detail) && lines.stream().filter(line -> line.getString().equals(detail)).count() == 1;
    }

    public boolean timed() { return this == BREWER || this == INFUSER || this == RICE; }

    public boolean working(AbstractContainerMenu menu) {
        try {
            var method = this == RICE ? "getCookProgressionScaled"
                    : this == BREWER ? "getBrewingTicks" : "getInfusingProgressInt";
            return ((Number) menu.getClass().getMethod(method).invoke(menu)).intValue() > 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect " + label + " progress", failure);
        }
    }

    public static void preparePot(ServerPlayer player, Level level, BlockPos pos) {
        // Replacing the last pot can drop its dirt straight into the new single-dirt input stack.
        if (level.getBlockEntity(pos) instanceof net.minecraft.world.Container previous
                && previous.getClass().getName().startsWith("net.darkhax.botanypots.")) previous.clearContent();
        // Dye left from another workstation is a valid in-world pot action.
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }

    public static final String CABINET = "host-cabinet";

    public static boolean cabinet(Level level, BlockPos pos, boolean open) {
        var state = level.getBlockState(pos);
        return state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN) == open
                && level.getBlockEntity(pos) instanceof net.minecraft.world.Container storage
                && storage.getContainerSize() == 27 && storage.isEmpty();
    }

    public static Item cabinetPie(String version, Function<String, Item> items) {
        // Refabricated 3.6.16 registers the hint on PlaceableItem but has no vanilla pumpkin pie callback.
        return version.equals("1.21.11") ? items.apply("farmersdelight:apple_pie") : net.minecraft.world.item.Items.PUMPKIN_PIE;
    }

    public static boolean pieTooltip(net.minecraft.client.Minecraft mc, Item expected) {
        var pie = mc.player.getInventory().getItem(TRANSFER_SLOT);
        var lines = net.minecraft.client.gui.screens.Screen.getTooltipFromItem(mc, pie);
        var placeable = net.minecraft.network.chat.Component.translatable("tooltip.farmersdelight.placeable").getString();
        var sneak = net.minecraft.network.chat.Component.translatable("tooltip.farmersdelight.placeable_sneaking").getString();
        return pie.is(expected) && pie.getCount() == 1
                && lines.stream().map(line -> line.getString()).filter(s -> s.equals(placeable) || s.equals(sneak)).count() == 1;
    }

    public static final String PRESENT = "host-supp-present";
    public static final String TRAPPED = "host-supp-trapped_present";
    public static final int TRANSFER_SLOT = 20;
    public static final String NOTE = "gift";

    public static boolean gift(String label) {
        return PRESENT.equals(label) || TRAPPED.equals(label);
    }

    public static boolean packedGift(Level level, BlockPos origin, ServerPlayer player, boolean trapped) {
        var tile = level.getBlockEntity(origin);
        if (!(tile instanceof net.minecraft.world.Container inventory)
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                || !player.getInventory().getItem(TRANSFER_SLOT).isEmpty()) return false;
        var gift = inventory.getItem(0);
        if (!gift.is(net.minecraft.world.item.Items.DIRT) || gift.getCount() != 1) return false;
        try {
            var type = tile.getClass();
            if (!(boolean) type.getMethod("isUnused").invoke(tile)) return false;
            if (trapped) return (boolean) type.getMethod("isPrimed").invoke(tile);
            return (boolean) type.getMethod("isPacked").invoke(tile)
                    && NOTE.equals(type.getMethod("getDescription").invoke(tile))
                    && player.getName().getString().equals(type.getMethod("getSender").invoke(tile));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect packed present", failure);
        }
    }

    public static boolean unwrapped(Level level, BlockPos origin, ServerPlayer player) {
        var tile = level.getBlockEntity(origin);
        var gift = player.getInventory().getItem(TRANSFER_SLOT);
        if (!(tile instanceof net.minecraft.world.Container inventory) || !inventory.isEmpty()
                || !gift.is(net.minecraft.world.item.Items.DIRT) || gift.getCount() != 1) return false;
        try {
            var type = tile.getClass();
            return !(boolean) type.getMethod("isPacked").invoke(tile)
                    && "".equals(type.getMethod("getDescription").invoke(tile))
                    && "".equals(type.getMethod("getSender").invoke(tile));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect unwrapped present", failure);
        }
    }

    public static int cannonPower(Level level, BlockPos origin) {
        var cannon = level.getBlockEntity(origin);
        try {
            return ((Number) cannon.getClass().getMethod("getPowerLevel").invoke(cannon)).intValue();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Cannon power", failure);
        }
    }

    public static int mysticalTicks(Level level, BlockPos origin, boolean server) {
        var pot = level.getBlockEntity(origin);
        try {
            var context = pot.getClass().getMethod("getRecipeContext").invoke(pot);
            var seed = (ItemStack) context.getClass().getMethod("getSeedItem").invoke(context);
            var cropClass = Class.forName("net.darkhax.botanypots.common.api.data.recipes.crop.Crop");
            var contextClass = Class.forName("net.darkhax.botanypots.common.api.context.BotanyPotContext");
            var holder = cropClass.getMethod("getCrop", Level.class, contextClass, ItemStack.class)
                    .invoke(null, level, context, seed);
            if (holder == null) {
                if (server) throw new IllegalStateException("Missing Inferium recipe for " + seed);
                return -1;
            }
            var id = holder.getClass().getMethod("id").invoke(holder);
            var crop = holder.getClass().getMethod("value").invoke(holder);
            // MysticalCrop inherits the BasicCrop network serializer. Match the named recipe
            // on both sides, and verify the addon owns the server recipe.
            var mystical = Class.forName("net.darkhax.botanypotsmystical.common.impl.data.recipe.crop.MysticalCrop");
            if (!id.toString().equals("botanypots:mysticalagriculture/crop/inferium_seeds")
                    || !(server ? mystical : mystical.getSuperclass()).isInstance(crop))
                throw new IllegalStateException("Wrong Inferium recipe " + id + " from " + crop.getClass());
            int ticks = (int) pot.getClass().getMethod("getRequiredGrowthTicks").invoke(pot);
            if (server && ticks <= 0) throw new IllegalStateException("Invalid Inferium growth time " + ticks);
            return ticks;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect planted Inferium crop", failure);
        }
    }

    /** Advance only the growth clock. The block must have recognized both inputs and harvest on its own. */
    public void grow(Level level, BlockPos origin, boolean legacy) {
        var pot = level.getBlockEntity(origin);
        try {
            if (legacy) {
                // Botany Pots 13.x uses 1200 ticks for carrot and Botany Trees 9.x uses 2400 for oak.
                pot.getClass().getMethod("addGrowth", int.class).invoke(pot, this == OAK ? 2399 : 1199);
            } else {
                int ticks = (int) pot.getClass().getMethod("getRequiredGrowthTicks").invoke(pot);
                if (ticks <= 0) throw new IllegalStateException(label + " has no growth recipe");
                pot.getClass().getMethod("updateGrowthTime", float.class).invoke(pot, (float) ticks - 1);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot advance Botany Pots growth", failure);
        }
    }

    private static boolean written(ItemStack stack) {
        return !stack.isEmpty() && !ItemStack.matches(stack, new ItemStack(stack.getItem()));
    }

    public boolean produced(AbstractContainerMenu menu, Function<String, Item> items) {
        var product = menu.getSlot(output(menu)).getItem();
        if (!product.is(items.apply(result)) || product.isEmpty()) return false;
        if (this == NOTICE && !written(product)) return false;
        if (this == INFUSER) {
            var original = new ItemStack(product.getItem());
            original.setDamageValue(7);
            if (product.getDamageValue() != 7 || ItemStack.matches(original, product)) return false;
        }
        return hopper() || product.getCount() == 1;
    }

    public record Harvest(int count, List<ItemStack> bonuses) {}

    public Harvest harvest(AbstractContainerMenu menu) {
        int slot = output(menu);
        // Random oak drops stay in their original cells when only the logs are shift-clicked.
        List<ItemStack> bonuses = this == OAK ? menu.slots.subList(slot + 1, menu.slots.size() - 36)
                .stream().map(s -> s.getItem().copy()).toList() : List.of();
        return new Harvest(menu.getSlot(slot).getItem().getCount(), bonuses);
    }

    public boolean claimed(Player player, AbstractContainerMenu menu, Function<String, Item> items, Harvest harvest) {
        if (harvest.count() <= 0 || player.getInventory().countItem(items.apply(result)) != harvest.count()) return false;
        if (this == NOTICE) {
            var inventory = player.getInventory();
            boolean retained = false;
            for (int i = 0; i < 36; i++) {
                var stack = inventory.getItem(i);
                if (stack.is(items.apply(result))) retained = written(stack);
            }
            if (!retained) return false;
        }
        if (this == BREWER && player.getInventory().countItem(items.apply(STAND)) != 1) return false;
        for (int i = 0; i < menu.slots.size() - 36; i++) {
            var stack = menu.getSlot(i).getItem();
            if ((this == POT || hopper() || this == INFERIUM) && i == 0) {
                if (!stack.is(items.apply(inputs.get(0).id())) || stack.getCount() != 1) return false;
            } else if (hopper() && i == 1) {
                if (!stack.is(items.apply(inputs.get(1).id())) || stack.getCount() != 1) return false;
            } else if (this == OAK && i > output(menu)) {
                if (!ItemStack.matches(harvest.bonuses().get(i - output(menu) - 1), stack)) return false;
            } else if (!stack.isEmpty()) return false;
        }
        for (var input : inputs)
            if (!input.id().equals(result) && player.getInventory().countItem(items.apply(input.id())) != 0) return false;
        return true;
    }
}
