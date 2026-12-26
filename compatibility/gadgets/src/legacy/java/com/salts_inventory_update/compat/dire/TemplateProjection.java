package com.salts_inventory_update.compat.dire;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4f;

/** Projection math for the 1.20.1 and 1.21.1 managers' direct GL viewport. */
public final class TemplateProjection {
    private TemplateProjection() {}

    public static DesktopWindowBounds panel(DesktopNativeRenderTarget target, int screenHeight, double scale,
                                            int dx, int dy, int x, int y, int width, int height) {
        // Both GL viewports count from the bottom. Translate in top-left GUI space.
        double ratio = target.guiScale() / scale;
        return new DesktopWindowBounds(
                (int) Math.round(x * ratio + dx * target.guiScale()),
                target.pixelHeight() - (int) Math.round((screenHeight - y) * ratio + dy * target.guiScale()),
                (int) Math.round(width * ratio), (int) Math.round(height * ratio));
    }

    public static void frame(Matrix4f pose, BlockPos first, BlockPos last, float panX, float panY, float zoom) {
        // The publisher's default translation is 1 - depthSpan. Leave visible
        // designs alone. If even the furthest block is behind the near plane,
        // frame the two inclusive corners as the newer publisher renderer does.
        int depth = Math.abs(last.getZ() - first.getZ());
        if (Math.min(first.getZ(), last.getZ()) + 1 - depth < 0) return;
        float w = Math.abs(last.getX() - first.getX()) + 1f;
        float h = Math.abs(last.getY() - first.getY()) + 1f;
        float d = depth + 1f;
        float radius = 0.5f * (float) Math.sqrt(w * w + h * h + d * d);
        // Retain the native rotation and the publisher's drag and wheel increments.
        pose.setTranslation(panX, -panY, zoom - 1f - 2.5f * radius)
                .translate(-0.5f * (first.getX() + last.getX() + 1),
                        -0.5f * (first.getY() + last.getY() + 1),
                        -0.5f * (first.getZ() + last.getZ() + 1));
    }
}
