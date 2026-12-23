package com.salts_inventory_update.compat.nativewindows;

import java.lang.reflect.Constructor;
import java.util.List;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

/** Preserve the publisher's concrete picture type without making Builder a required mod. */
public final class ScanPictures {
    private static final Constructor<?> STATE = constructor();

    private ScanPictures() {}

    private static Constructor<?> constructor() {
        try {
            return Class.forName("mcjty.rftoolsbuilder.shapes.ScanPreviewRenderer$State")
                    .getConstructor(List.class, Matrix4f.class, int.class, int.class, int.class, int.class,
                            Matrix3x2f.class, ScreenRectangle.class);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve the RFTools scan preview", failure);
        }
    }

    public static Object create(List<?> meshes, Matrix4f camera, ScreenRectangle area, ScreenRectangle clip) {
        try {
            // The host already applied the original GUI pose to the destination.
            return STATE.newInstance(meshes, camera, area.left(), area.top(), area.right(), area.bottom(),
                    new Matrix3x2f(), clip);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot position the RFTools scan preview", failure);
        }
    }
}
