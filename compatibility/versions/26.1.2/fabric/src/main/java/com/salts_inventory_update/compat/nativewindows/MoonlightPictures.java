package com.salts_inventory_update.compat.nativewindows;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;

/** Only initialized when a Moonlight picture is visible in a hosted screen. */
public final class MoonlightPictures {
    private static final Method DRAWER;
    private static final Method LIGHTING;
    private static final Constructor<?> STATE;

    static {
        try {
            var type = Class.forName("net.mehvahdjukaar.moonlight.api.client.gui.QuickPictureInPicture$State");
            DRAWER = type.getMethod("drawer");
            LIGHTING = type.getMethod("lighting");
            STATE = type.getConstructor(DRAWER.getReturnType(), LIGHTING.getReturnType(),
                    int.class, int.class, int.class, int.class, float.class, Matrix3x2f.class, ScreenRectangle.class);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Moonlight's quick picture state", failure);
        }
    }

    private MoonlightPictures() {}

    public static Object move(Object source, ScreenRectangle area, ScreenRectangle clip, float scale) {
        try {
            // The pose is already folded into the destination. Render the publisher's
            // model and lighting once at its full size, with only the visible part exposed.
            return STATE.newInstance(DRAWER.invoke(source), LIGHTING.invoke(source),
                    area.left(), area.top(), area.right(), area.bottom(), scale, new Matrix3x2f(), clip);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot position Moonlight's quick picture", failure);
        }
    }
}
