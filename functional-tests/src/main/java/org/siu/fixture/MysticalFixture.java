package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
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
    public static final String PICK = "mysticalagriculture:supremium_pickaxe";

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
        if (name.equals(TABLE)) return filled ? stack.isEmpty() : stack.getCount() == 1;
        return stack.is(Items.OAK_LOG) && stack.getCount() == 3;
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

    private static Object inspect(AbstractContainerMenu menu, String getter) {
        try {
            return menu.getClass().getMethod(getter).invoke(menu);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Missing machine state " + getter, ex);
        }
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, String name, Item pick) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block));
        player.getInventory().setItem(9, name.equals(TABLE) ? new ItemStack(pick) : new ItemStack(Items.OAK_LOG, 3));
        player.getInventory().setItem(10, new ItemStack(Items.COAL, 4));
        player.inventoryMenu.broadcastFullState();
    }
}
