package com.salts_inventory_update.compat.nativewindows;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;

/** Keep the opaque tank well's coverage while the publisher blends the still sprite over it. */
public final class XyTankLayer {
    private XyTankLayer() {}

    public static void draw(boolean markedTank, Operation<Void> draw, Object... args) {
        if (!markedTank || DesktopNativeRenderTarget.current().isEmpty()) {
            draw.call(args);
            return;
        }
        try (var stack = MemoryStack.stackPush()) {
            var mask = stack.malloc(4);
            GL11.glGetBooleanv(GL11.GL_COLOR_WRITEMASK, mask);
            if (mask.get(3) == 0) {
                draw.call(args);
                return;
            }
            boolean red = mask.get(0) != 0, green = mask.get(1) != 0, blue = mask.get(2) != 0;
            GL11.glColorMask(red, green, blue, false);
            try {
                draw.call(args);
            } finally {
                GL11.glColorMask(red, green, blue, true);
            }
        }
    }
}
