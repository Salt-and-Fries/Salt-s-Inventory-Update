package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;

/** Shared station setup and independent state checks for publisher and SIU runs. */
public final class McJtyFixture {
    private McJtyFixture() {}

    public static final String[] PROJECTORS = {
            "rf-shield_block1", "rf-shield_block2", "rf-shield_block3", "rf-shield_block4"
    };

    // Keep each tier present at a distinct position until all menus have closed.
    // The standard station is two blocks east of the player in both drivers.
    public static BlockPos position(BlockPos station, String name) {
        return switch (name) {
            case "rf-shield_block1" -> station.north(2);
            case "rf-shield_block2" -> station.south(2);
            case "rf-shield_block3" -> station.west(2).north(2);
            case "rf-shield_block4" -> station.west(2).south(2);
            default -> station;
        };
    }

    /** These stations are set up by the integrated server without a placement
     * packet. Send the same final state that an ordinary use-on request returns
     * to the placing player before another use tries to open the machine. */
    public static void placed(ServerPlayer player, Level level, BlockPos pos, Block block) {
        if (!ready(level, pos, block)) throw new IllegalStateException(
                "Missing server machine at " + pos + " state " + level.getBlockState(pos));
        player.connection.send(new ClientboundBlockUpdatePacket(level, pos));
    }

    public static boolean ready(Level level, BlockPos pos, Block block) {
        if (level.getBlockState(pos).getBlock() != block) return false;
        var entity = level.getBlockEntity(pos);
        return entity != null && !entity.isRemoved() && entity.getBlockState().getBlock() == block;
    }

    public static boolean cleared(Level level, BlockPos station, String name) {
        var pos = position(station, name);
        return level.isEmptyBlock(pos) && level.getBlockEntity(pos) == null;
    }

    public static String describe(Level level, BlockPos station, String step) {
        if (station == null || level == null) return "";
        for (String projector : PROJECTORS) {
            if (!step.contains(projector)) continue;
            var pos = position(station, projector);
            var tile = level.getBlockEntity(pos);
            return ", " + projector + " at " + pos + " state " + level.getBlockState(pos)
                    + " air " + level.isEmptyBlock(pos) + " entity " + tile
                    + (tile == null ? "" : " removed " + tile.isRemoved() + " state " + tile.getBlockState());
        }
        return "";
    }

    public static void requireCleared(Level level, BlockPos station, String name) {
        if (!cleared(level, station, name)) {
            var pos = position(station, name);
            throw new IllegalStateException("Server kept " + name + " at " + pos + " state "
                    + level.getBlockState(pos) + " entity " + level.getBlockEntity(pos));
        }
    }

    public static void verifyAxes(java.nio.file.Path path, int guiWidth, double x, double y) {
        try {
            var image = javax.imageio.ImageIO.read(path.toFile());
            double scale = (double) image.getWidth() / guiWidth;
            int axes = 0;
            for (int row = (int) ((y - 40) * scale); row < (y + 40) * scale; row++) {
                for (int col = (int) ((x - 55) * scale); col < (x + 55) * scale; col++) {
                    int rgb = image.getRGB(col, row);
                    int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                    if (r > 120 && g < 64 && b < 64) axes |= 1;
                    if (g > 120 && r < 64 && b < 64) axes |= 2;
                    if (b > 120 && r < 64 && g < 64) axes |= 4;
                    if (axes == 7) return;
                }
            }
            throw new IllegalStateException("Scanner projection missing RGB axes, visible mask " + axes);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot read scanner preview", e);
        }
    }

    public static boolean pauses(Level level, BlockPos pos, String minecraft) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) throw new IllegalStateException("Missing timer at " + pos);
        try {
            if (minecraft.equals("1.20.1")) {
                var field = tile.getClass().getDeclaredField("redstonePauses");
                field.setAccessible(true);
                return field.getBoolean(tile);
            }
            return (boolean) tile.getClass().getMethod("isRedstonePauses").invoke(tile);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read timer state", failure);
        }
    }
}
