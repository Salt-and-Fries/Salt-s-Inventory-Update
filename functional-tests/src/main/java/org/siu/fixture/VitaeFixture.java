package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Populate a seal as a generated mini-dungeon would. A blank seal has no eligible keys. */
public final class VitaeFixture {
    public static final String SEAL = "neovitae:dungeon_seal";
    public static final String KEY = "neovitae:simple_key";

    private VitaeFixture() {}

    public static void prepare(ServerPlayer player, String id) {
        if (id.equals("neovitae:input_routing_node") || id.equals("neovitae:sanguine_crafter")) {
            player.getInventory().setItem(9, new ItemStack(net.minecraft.world.item.Items.COAL, 3));
            player.getInventory().setItem(10, new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));
            player.inventoryMenu.broadcastFullState();
        }
    }

    public static void seal(ServerPlayer player, ServerLevel level, BlockPos pos, Item key) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) throw new IllegalStateException("Dungeon seal missing at " + pos);
        var room = BuiltInRegistries.ITEM.getKey(key).withPath("mini_dungeon");
        try {
            tile.getClass().getMethod("initialize", BlockPos.class, BlockPos.class, Direction.class,
                    String.class, List.class).invoke(tile, pos.below(), pos, Direction.NORTH, "mini_dungeon", List.of(room));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not set the dungeon seal's room pool", failure);
        }
        player.getInventory().setItem(9, new ItemStack(key));
        player.inventoryMenu.broadcastFullState();
    }
}
