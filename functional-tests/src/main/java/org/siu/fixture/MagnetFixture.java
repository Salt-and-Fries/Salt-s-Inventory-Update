package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Read the publisher's live item and block settings on each side of the connection. */
public final class MagnetFixture {
    public static final String ITEM = "simplemagnets:advancedmagnet";
    private MagnetFixture() {}

    public static int value(Level level, BlockPos pos, Player player, boolean held) {
        try {
            if (!held) {
                var tile = level.getBlockEntity(pos);
                if (tile == null) throw new IllegalStateException("Missing coil at " + pos);
                return (int) tile.getClass().getMethod("getRangeX").invoke(tile);
            }
            var stack = player.getMainHandItem();
            var magnet = stack.getItem();
            // Before data components the item reads the "items" flag from
            // ordinary NBT. Ask its own predicate to supply the default.
            if (java.util.Arrays.stream(magnet.getClass().getFields()).noneMatch(field -> field.getName().equals("SETTINGS"))) {
                var tag = stack.getClass().getMethod("getTag").invoke(stack);
                if (tag == null) return 1;
                var read = magnet.getClass().getDeclaredMethod("canPickupItems", tag.getClass());
                read.setAccessible(true);
                return (boolean) read.invoke(magnet, tag) ? 1 : 0;
            }
            var type = magnet.getClass().getField("SETTINGS").get(null);
            var settings = stack.getClass().getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                    .invoke(stack, type);
            if (settings == null) settings = Class.forName("com.supermartijn642.simplemagnets.AdvancedMagnet$Settings")
                    .getMethod("defaultSettings").invoke(null);
            return (boolean) settings.getClass().getMethod("collectItems").invoke(settings) ? 1 : 0;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing magnet state", error);
        }
    }

    public static int x(boolean held) { return held ? 19 : 28; }
    public static int y(boolean held, boolean restore) { return held ? 46 : restore ? 42 : 68; }
}
