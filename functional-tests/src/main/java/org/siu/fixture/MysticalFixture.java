package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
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

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block));
        player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG, 3));
        player.getInventory().setItem(10, new ItemStack(Items.COAL, 4));
        player.inventoryMenu.broadcastFullState();
    }
}
