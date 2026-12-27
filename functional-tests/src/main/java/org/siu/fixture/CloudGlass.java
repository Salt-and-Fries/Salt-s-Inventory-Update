package org.siu.fixture;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;

/** Exercise the publisher camera layer at the real eye position, without changing the floor. */
public enum CloudGlass {
    RED("red"), BLUE("blue"), CLEAR("clear");

    public final String label;
    private final String block;

    CloudGlass(String color) {
        label = "cloud-" + color;
        block = color.equals("clear") ? "minecraft:air" : "cloudglass:" + color + "_cloud_glass";
    }

    public void place(Player player, Consumer<String> command) {
        var pos = BlockPos.containing(player.getEyePosition());
        command.accept("setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + block);
        if (!present(player)) throw new IllegalStateException("Wrong block at eye level after " + label);
    }

    public boolean present(Player player) {
        var state = player.level().getBlockState(BlockPos.containing(player.getEyePosition()));
        return block.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
    }
}
