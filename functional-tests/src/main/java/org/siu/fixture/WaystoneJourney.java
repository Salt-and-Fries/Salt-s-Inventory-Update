package org.siu.fixture;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Give the original and desktop launches the same real, server-owned destination. */
public final class WaystoneJourney {
    public static final String DESTINATION = "Courtyard";
    private static final String BASE = "net.blay09.mods.waystones.";

    private WaystoneJourney() {}

    public static BlockPos destination(BlockPos origin) { return origin.offset(11, 0, 0); }

    public static boolean activate(String version, ServerPlayer player, ServerLevel level, BlockPos origin) {
        var pos = destination(origin);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
        boolean legacy = version.equals("1.20.1");
        boolean typed = version.startsWith("26.");
        try {
            var style = Class.forName(BASE + (typed ? "api.WaystoneTypes" : "api.WaystoneStyles"))
                    .getField(typed ? "ANDESITE" : "DEFAULT").get(null);
            var place = api().getMethod("placeWaystone", legacy || version.equals("1.21.1") ? Level.class : ServerLevel.class,
                    BlockPos.class, Class.forName(BASE + (typed ? "api.WaystoneType" : "api.WaystoneStyle")));
            var stone = ((Optional<?>) place.invoke(null, level, pos, style)).orElseThrow();
            Class.forName(BASE + (legacy ? "api.IMutableWaystone" : "api.MutableWaystone"))
                    .getMethod("setName", legacy ? String.class : Component.class)
                    .invoke(stone, legacy ? DESTINATION : Component.literal(DESTINATION));
            Class.forName(BASE + "core.PlayerWaystoneManager").getMethod("activateWaystone", Player.class,
                    Class.forName(BASE + (legacy ? "api.IWaystone" : "api.Waystone"))).invoke(null, player, stone);
            return activated(player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not activate the Waystones destination", failure);
        }
    }

    public static boolean activated(Player player) {
        try {
            return includesDestination(api().getMethod("getActivatedWaystones", Player.class).invoke(null, player));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not read activated waystones", failure);
        }
    }

    public static boolean listed(AbstractContainerMenu menu) {
        try {
            return includesDestination(menu.getClass().getMethod("getWaystones").invoke(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not read the Waystones selection", failure);
        }
    }

    private static Class<?> api() throws ClassNotFoundException { return Class.forName(BASE + "api.WaystonesAPI"); }

    public static String text(Object name) {
        return name instanceof Component component ? component.getString() : name.toString();
    }

    private static boolean includesDestination(Object list) throws ReflectiveOperationException {
        for (var stone : (Collection<?>) list) {
            if (DESTINATION.equals(text(stone.getClass().getMethod("getName").invoke(stone)))) return true;
        }
        return false;
    }
}
