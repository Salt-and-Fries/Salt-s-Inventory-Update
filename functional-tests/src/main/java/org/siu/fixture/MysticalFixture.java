package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Stock identical players, then let the two clients open the publisher block. */
public final class MysticalFixture {
    private MysticalFixture() {}

    public static List<String> blocks(String version) {
        List<String> ids = new ArrayList<>();
        for (String name : List.of("tinkering_table", "enchanter", "seed_reprocessor", "soul_extractor",
                "harvester", "soulium_spawner", version.equals("1.20.1") ? "inferium_furnace" : "furnace"))
            ids.add("mysticalagriculture:" + name);
        if (version.equals("26.1.2")) ids.add("mysticalagriculture:ore_infuser");
        if (!version.equals("1.20.1")) {
            for (String name : List.of("infuser", "crafter", "farmer", "fertilizer", "infusion_altarnator",
                    "awakening_altarnator", "enchanternator")) ids.add("mysticalautomation:" + name);
        }
        return ids;
    }

    public static String menu(String block) {
        return switch (block) {
            case "mysticalagriculture:inferium_furnace" -> "minecraft:furnace";
            case "mysticalagriculture:seed_reprocessor" -> "mysticalagriculture:reprocessor";
            default -> block;
        };
    }

    public static final String TABLE = "mystical-tinkering_table";
    private static final String PICK = "mysticalagriculture:supremium_pickaxe";
    private static final String AUGMENT = "mysticalagriculture:mining_aoe_i_augment";

    /** The right-hand slot mirrors an attachment on the pick. Taking the pick
     *  must leave no loose augment behind, and reinserting it must restore the
     *  actual attachment without a second payment. */
    public enum Tinker {
        AUGMENTED(true, 1), STORED(false, 0), RESTORED(true, 0), DETACHED(false, 1);

        public final boolean insert;
        public final int tableSlot, playerSlot;

        Tinker(boolean insert, int slot) {
            this.insert = insert;
            this.tableSlot = slot;
            this.playerSlot = slot == 0 ? 9 : 11;
        }

        public String label() { return TABLE + "-" + name().toLowerCase(java.util.Locale.ROOT); }

        public boolean holding(ItemStack cursor) {
            return cursor.getCount() == 1 && is(cursor, tableSlot == 0 ? PICK : AUGMENT);
        }

        public boolean matches(AbstractContainerMenu menu, Player player, ItemStack cursor) {
            return tableMatches(menu, player, cursor, this != STORED, this != DETACHED);
        }
    }

    private static boolean tableMatches(AbstractContainerMenu menu, Player player, ItemStack cursor,
                                        boolean loaded, boolean attached) {
        if (!cursor.isEmpty() || !menu.getCarried().isEmpty() || menu.getSlot(1).isActive() != loaded) return false;
        var tool = menu.getSlot(0).getItem();
        var mirror = menu.getSlot(1).getItem();
        if (!loaded && !tool.isEmpty()) return false;
        if (loaded && attached ? !is(mirror, AUGMENT) || mirror.getCount() != 1 : !mirror.isEmpty()) return false;
        for (int i = 2; i <= 6; i++) if (menu.getSlot(i).hasItem()) return false;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (i == 9 && !loaded) {
                tool = stack;
            } else if (i == 10) {
                if (!stack.is(Items.COAL) || stack.getCount() != 4) return false;
            } else if (i == 11 && !attached) {
                if (!is(stack, AUGMENT) || stack.getCount() != 1) return false;
            } else if (!stack.isEmpty()) return false;
        }
        if (!is(tool, PICK) || tool.getCount() != 1) return false;
        try {
            var getter = Class.forName("com.blakebr0.mysticalagriculture.api.util.AugmentUtils")
                    .getMethod("getAugment", ItemStack.class, int.class);
            var augment = getter.invoke(null, tool, 0);
            return attached ? augment != null && "mysticalagriculture:mining_aoe_i".equals(inspect(augment, "getId").toString())
                    : augment == null;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot read the pick's attached augment", ex);
        }
    }

    private static boolean is(ItemStack stack, String id) {
        return !stack.isEmpty() && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    public static final String REPROCESSOR = "mystical-seed_reprocessor";
    public static final String CRAFTER = "mystical-crafter";

    public enum Stage {
        PATTERN("jei-preview"), STOCK("stock"), SPLIT("split"), RUNNING("running"), RUNNING_SPLIT("running"),
        FINISHED("finished"), COLLECTED("collected");

        public final String suffix;
        Stage(String suffix) { this.suffix = suffix; }
    }

    /** Only physical input and output count towards the balance. The pattern
     *  and its hidden result must survive crafting but can never be collected. */
    public enum Cycle {
        INFERIUM("inferium"),
        ENTRO("entro"),
        EMERALDS(CRAFTER, 11, 9, 9, 10, 11, "minecraft:emerald", "minecraft:emerald_block", 1);

        public final String label;
        public final int source, amount, input, fuel, output;
        private final String ingredient, result;
        private final int yieldCount;

        Cycle(String crop) {
            this(REPROCESSOR, 9, 1, 1, 2, 3, "mysticalagriculture:" + crop + "_seeds",
                    "mysticalagriculture:" + crop + "_essence", 2);
        }

        Cycle(String label, int source, int amount, int input, int fuel, int output,
              String ingredient, String result, int yieldCount) {
            this.label = label;
            this.ingredient = ingredient;
            this.result = result;
            this.yieldCount = yieldCount;
            this.source = source;
            this.amount = amount;
            this.input = input;
            this.fuel = fuel;
            this.output = output;
        }

        public static Cycle crop(String scenario) {
            return scenario.equals("atm10") || scenario.equals("atm11") ? ENTRO : INFERIUM;
        }

        public boolean payment(ItemStack stack) {
            return stack.getCount() == amount && is(stack, ingredient);
        }

        private boolean product(ItemStack stack) {
            return stack.getCount() == yieldCount && is(stack, result);
        }

        public boolean matches(Stage stage, AbstractContainerMenu menu, Player player, ItemStack cursor, String version) {
            if (!cursor.isEmpty() || !menu.getCarried().isEmpty()) return false;
            if (this == EMERALDS) {
                for (int i = 12; i <= 20; i++) {
                    var cell = menu.getSlot(i);
                    var item = cell.getItem();
                    if (cell.mayPickup(player) || !item.is(Items.EMERALD) || item.getCount() != 1) return false;
                }
                if (!product((ItemStack) inspect(menu, "getResult"))) return false;
            }
            boolean split = stage == Stage.SPLIT || stage == Stage.RUNNING_SPLIT;
            for (int i = 0; i <= output; ++i) {
                var stack = menu.getSlot(i).getItem();
                if (split && i >= 1 && i <= input) {
                    if (!stack.is(Items.EMERALD) || stack.getCount() != 1) return false;
                } else if (i == input && (stage == Stage.STOCK || stage == Stage.RUNNING)) {
                    if (!payment(stack)) return false;
                } else if (i == output && stage == Stage.FINISHED) {
                    if (!product(stack)) return false;
                } else if (!stack.isEmpty()) return false;
            }
            int awards = 0;
            for (int i = 0; i < 36; ++i) {
                var stack = player.getInventory().getItem(i);
                if (i == source && stage == Stage.PATTERN) {
                    if (!payment(stack)) return false;
                } else if (i == 9 && this == EMERALDS) {
                    if (!stack.is(Items.OAK_LOG) || stack.getCount() != 3) return false;
                } else if (i == 10 && (stage == Stage.PATTERN || stage == Stage.STOCK || stage == Stage.SPLIT)) {
                    if (!stack.is(Items.COAL) || stack.getCount() != 1) return false;
                } else if (!stack.isEmpty()) {
                    if (!product(stack)) return false;
                    awards++;
                }
            }
            if (awards != (stage == Stage.COLLECTED ? 1 : 0)) return false;
            if (stage != Stage.RUNNING && stage != Stage.RUNNING_SPLIT) return true;
            // Legacy Cucumber syncs the Reprocessor tile. Newer releases moved
            // the bars into menu data, and both Crafters use the latter model.
            Object state = this != EMERALDS && !version.equals("26.1.2")
                    ? player.level().getBlockEntity((BlockPos) inspect(menu, "getBlockPos")) : menu;
            return state != null && (int) inspect(state, "getProgress") >= 16;
        }
    }

    public record Selector(int x, int y, int selected, String getter) {
        public boolean matches(AbstractContainerMenu menu, int value) {
            return (int) inspect(menu, getter) == value;
        }
    }

    public static Selector selector(String name) {
        return switch (name) {
            case "mystical-infuser" -> new Selector(128, 60, 1, "getSelectedIndex");
            case "mystical-enchanternator" -> new Selector(174, 79, 3, "getSelectedLevel");
            default -> null;
        };
    }

    public static int initialCount(String name) { return name.equals(TABLE) ? 1 : 3; }

    // The table holds a physical tool. The recipe machines copy a single-item
    // template while the original stack stays on the player's cursor.
    public static int cursorAfterClick(String name, boolean filled) {
        if (name.equals(TABLE)) return filled ? 0 : 1;
        return filled ? 3 : 0;
    }

    public static boolean authoritative(String name, ServerPlayer player, AbstractContainerMenu menu, boolean filled) {
        if (!loaded(name, menu, filled)) return false;
        var stack = player.getInventory().getItem(9);
        if (name.equals(TABLE)) return tableMatches(menu, player, player.inventoryMenu.getCarried(), filled, false);
        return stack.is(Items.OAK_LOG) && stack.getCount() == 3;
    }

    /** Every physical input is gated by its corresponding pattern cell.
     *  Exercise both matching and nonmatching stacks, including after clearing. */
    public static boolean accepts(String name, AbstractContainerMenu menu, Item ingredient, int cells) {
        int size = target(name) - 3;
        var candidate = new ItemStack(ingredient);
        var wrong = new ItemStack(Items.STONE);
        for (int i = 0; i < size; ++i) {
            var slot = menu.getSlot(1 + i);
            if (slot.mayPlace(candidate) != (i < cells) || slot.mayPlace(wrong)) return false;
        }
        return !menu.getSlot(2 + size).mayPlace(candidate);
    }

    public static List<Integer> outputs(String name) {
        return switch (name) {
            case "mystical-farmer" -> List.of(5, 13); // opposite corners of the 3x3 output area
            case "mystical-infuser" -> List.of(9);
            default -> target(name) > 0 ? List.of(target(name) - 1) : List.of();
        };
    }

    public static String outputLabel(String name, int slot) {
        if (name.equals("mystical-farmer")) return name + (slot == 5 ? "-output-first" : "-output-last");
        return name + "-output";
    }

    /** Immediately after probing the output, the three logs must be entirely
     *  on the cursor or entirely in that slot, never duplicated or dropped. */
    public static boolean outputState(String name, int slot, AbstractContainerMenu menu, Player player,
                                      ItemStack cursor, boolean inserted) {
        if (!player.getInventory().getItem(9).isEmpty() || target(name) > 0 && !loaded(name, menu, false)) return false;
        if (name.equals("mystical-farmer")) {
            for (int i = 5; i <= 13; ++i)
                if (i != slot && menu.getSlot(i).hasItem()) return false;
        }
        var output = menu.getSlot(slot).getItem();
        var logs = inserted ? output : cursor;
        return logs.is(Items.OAK_LOG) && logs.getCount() == 3 && (inserted ? cursor : output).isEmpty();
    }

    public static int target(String name) {
        return switch (name) {
            case TABLE -> 0;
            case "mystical-crafter", "mystical-infusion_altarnator", "mystical-awakening_altarnator" -> 12;
            case "mystical-enchanternator" -> 6;
            default -> -1;
        };
    }

    public static boolean loaded(String name, AbstractContainerMenu menu, boolean filled) {
        var stack = menu.getSlot(target(name)).getItem();
        if (name.equals(TABLE)) return stack.isEmpty() != filled && menu.getSlot(1).isActive() == filled;
        if (filled ? !stack.is(Items.OAK_LOG) || stack.getCount() != 1 : !stack.isEmpty()) return false;
        if (!name.equals("mystical-crafter")) return true;
        var result = (ItemStack) inspect(menu, "getResult");
        return filled ? result.is(Items.OAK_PLANKS) && result.getCount() == 4 : result.isEmpty();
    }

    private static Object inspect(Object menu, String getter) {
        try {
            return menu.getClass().getMethod(getter).invoke(menu);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Missing machine state " + getter, ex);
        }
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, String name,
                             String scenario, Function<String, Item> item) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block));
        var inventory = player.getInventory();
        inventory.setItem(9, switch (name) {
            case TABLE -> new ItemStack(item.apply(PICK));
            case REPROCESSOR -> new ItemStack(item.apply(Cycle.crop(scenario).ingredient));
            default -> new ItemStack(Items.OAK_LOG, 3);
        });
        inventory.setItem(10, new ItemStack(Items.COAL, name.equals(CRAFTER) || name.equals(REPROCESSOR) ? 1 : 4));
        if (name.equals(CRAFTER)) inventory.setItem(11, new ItemStack(Items.EMERALD, Cycle.EMERALDS.amount));
        if (name.equals(TABLE)) inventory.setItem(11, new ItemStack(item.apply(AUGMENT)));
        player.inventoryMenu.broadcastFullState();
    }
}
