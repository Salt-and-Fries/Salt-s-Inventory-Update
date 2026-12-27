package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Exercise each publisher's placement code, including its own variants and vanilla entity types. */
public enum ChestVessel {
    ECHO("deeperdarker", "echo_chest_boat"),
    BAOBAB("regions_unexplored", "baobab_chest_boat"),
    CANOPY("twilightforest", "canopy_chest_boat"),
    GRONGLE("undergarden", "grongle_chest_boat"),
    AURUM("forbidden_arcanus", "aurum_chest_boat"),
    ALDER("witchery", "alder_chest_boat"),
    BANYIN("eternal_starlight", "banyin_chest_boat"),
    JINGLESTEM("eternal_starlight", "jinglestem_chest_raft"),
    OTHERPLANKS("occultism", "otherplanks_chest_boat");

    public final String mod;
    public final String prefix;
    private final String item;

    ChestVessel(String mod, String path) {
        this.mod = mod;
        this.item = mod + ":" + path;
        this.prefix = "boats-" + path.substring(0, path.indexOf('_')) + "-";
    }

    public int spawn(ServerPlayer player, ServerLevel level, BlockPos origin, Function<String, Item> items) {
        var dock = origin.north(3);
        level.setBlock(dock.below(), Blocks.STONE.defaultBlockState(), 3);
        player.teleportTo(dock.getX() + 0.5, dock.getY(), dock.getZ() + 0.5);
        player.setYRot(0);
        player.setXRot(30);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items.apply(item)));
        var pool = origin.below();
        for (var pos : BlockPos.betweenClosed(pool.offset(-1, 0, -1), pool.offset(1, 0, 1))) {
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
        }
        player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);
        var vessels = level.getEntities((Entity) null, new AABB(origin).inflate(1),
            entity -> entity instanceof Container storage && storage.getContainerSize() == 27);
        if (vessels.size() != 1) throw new IllegalStateException(item + " spawned " + vessels.size() + " chest vessels");
        // Stop drifting before testing the same inventory from shore and aboard.
        for (var pos : BlockPos.betweenClosed(pool.offset(-1, 0, -1), pool.offset(1, 0, 1)))
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
        var boat = vessels.get(0);
        boat.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
        FireproofBoat.load(player, boat);
        return boat.getId();
    }
}
