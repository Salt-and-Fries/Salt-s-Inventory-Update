package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Only prepare the block entity and stock. Both observers then use the real block. */
public final class EasyVillagerFixture {
    private EasyVillagerFixture() {}

    public static final String VILLAGER = "easy_villagers:villager";
    public static final String TRADER = "villager-trader";

    public static List<String> blocks(String version) {
        return version.equals("1.20.1")
                ? List.of("auto_trader", "breeder", "converter", "incubator", "farmer", "iron_farm", "trader")
                : List.of("auto_trader", "breeder", "converter", "incubator", "farmer", "iron_farm", "inventory_viewer", "trader");
    }

    public static String menu(String block) {
        return switch (block) {
            case "trader" -> "minecraft:merchant";
            case "iron_farm", "farmer" -> "easy_villagers:output";
            default -> "easy_villagers:" + block;
        };
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, Item villager, String name) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        if (name.equals("villager-auto_trader") || name.equals(TRADER) || name.equals("villager-inventory_viewer")) {
            var owner = level.getBlockEntity(pos);
            if (owner == null) throw new IllegalStateException("No Easy Villagers block entity at " + pos);
            try {
                if (!name.equals("villager-inventory_viewer"))
                    owner.getClass().getMethod("setWorkstation", Block.class).invoke(owner, Blocks.COMPOSTER);
                owner.getClass().getMethod("setVillager", ItemStack.class).invoke(owner, new ItemStack(villager));
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException("Cannot install villager for " + name, ex);
            }
        }
        player.getInventory().setItem(9, switch (name) {
            case "villager-breeder" -> new ItemStack(Items.BREAD, 4);
            case "villager-inventory_viewer" -> new ItemStack(Items.IRON_HELMET);
            case "villager-converter" -> new ItemStack(villager);
            default -> new ItemStack(Items.EMERALD, 12);
        });
        player.inventoryMenu.broadcastFullState();
    }
}
