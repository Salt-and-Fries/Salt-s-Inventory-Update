package com.salts_inventory_update.compat.nativewindows;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;

/** Immediate draws over a known opaque well. Keep the well's alpha for the desktop composite. */
public final class LegacyFluidLayer {
    private LegacyFluidLayer() {}

    public static void blended(boolean opaqueWell, Operation<Void> draw, Object... args) {
        if (opaqueWell) render(false, draw, args);
        else draw.call(args);
    }

    public static void cutout(Operation<Void> draw, Object... args) {
        render(true, draw, args);
    }

    private static void render(boolean cutout, Operation<Void> draw, Object[] args) {
        if (DesktopNativeRenderTarget.current().isEmpty()) {
            draw.call(args);
            return;
        }
        try (var stack = MemoryStack.stackPush()) {
            var mask = stack.malloc(4);
            GL11.glGetBooleanv(GL11.GL_COLOR_WRITEMASK, mask);
            boolean red = mask.get(0) != 0, green = mask.get(1) != 0, blue = mask.get(2) != 0;
            boolean alpha = mask.get(3) != 0;
            // The publisher's immediate cutout batches expect blending off.
            // XyCraft instead blends over its existing gauge and scale.
            boolean blend = cutout && GL11.glIsEnabled(GL11.GL_BLEND);
            if (blend) GL11.glDisable(GL11.GL_BLEND);
            if (alpha) GL11.glColorMask(red, green, blue, false);
            try {
                draw.call(args);
            } finally {
                if (alpha) GL11.glColorMask(red, green, blue, true);
                if (blend) GL11.glEnable(GL11.GL_BLEND);
            }
        }
    }
}
