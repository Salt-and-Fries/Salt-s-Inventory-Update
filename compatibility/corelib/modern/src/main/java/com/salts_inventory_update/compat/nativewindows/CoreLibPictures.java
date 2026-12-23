package com.salts_inventory_update.compat.nativewindows;

import java.lang.reflect.Constructor;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;

/** Resolve the optional renderer only when a Core Lib picture actually reaches a window. */
public final class CoreLibPictures {
    private CoreLibPictures() {}
    private static final Constructor<?> STATE = constructor();

    private static Constructor<?> constructor() {
        try {
            return Class.forName("com.supermartijn642.core.gui.ArbitraryPictureInPictureRenderer$State")
                    .getConstructor(int.class, int.class, int.class, int.class, Matrix3x2f.class,
                            ScreenRectangle.class, ScreenRectangle.class, BiConsumer.class);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve the Core Lib preview", failure);
        }
    }

    public static Object create(ScreenRectangle area, ScreenRectangle clip, BiConsumer<?, ?> rendering) {
        try {
            // The rendered model stays in the callback. Its quad's translation
            // and scale are already included in the desktop destination.
            return STATE.newInstance(area.left(), area.top(), area.width(), area.height(),
                    new Matrix3x2f(), clip, clip, rendering);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot position the Core Lib preview", failure);
        }
    }
}
