package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Read the timer's actual state, independently of the checkbox and its local animation. */
public final class McJtyFixture {
    private McJtyFixture() {}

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
