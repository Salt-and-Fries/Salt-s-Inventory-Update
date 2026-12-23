package com.salts_inventory_update.compat.nativewindows;

import java.lang.reflect.Constructor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.world.level.block.state.BlockState;

/** Resolved on first use by Chisel 3's client renderer only. */
public final class CarvingPictures {
    private static final Constructor<?> STATE = constructor();
    private CarvingPictures() {}

    private static Constructor<?> constructor() {
        try {
            return Class.forName("io.github.chiselteam.chisel.client.gui.preview.PreviewPIPState")
                    .getConstructor(BlockState.class, int[][].class, float.class, float.class,
                            float.class, float.class, float.class, float.class,
                            int.class, int.class, int.class, int.class, ScreenRectangle.class);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Chisel 3 preview", failure);
        }
    }

    public static Object move(BlockState block, int[][] positions, float rotX, float rotY, float zoom,
                              float scale, float centerX, float centerY, ScreenRectangle area, ScreenRectangle scissor) {
        try {
            return STATE.newInstance(block, positions, rotX, rotY, zoom, scale, centerX, centerY,
                    area.left(), area.top(), area.right(), area.bottom(), scissor);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot position Chisel 3 preview", failure);
        }
    }
}
