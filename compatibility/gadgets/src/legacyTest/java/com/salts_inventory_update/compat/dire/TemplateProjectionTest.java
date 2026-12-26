package com.salts_inventory_update.compat.dire;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class TemplateProjectionTest {
    @Test void alignsLegacyViewportEdgesInCroppedCapture() {
        // 640 x 360 GUI. The capture starts at (219, 87) and the preview at (220, 105).
        for (int scale : new int[]{2, 3}) {
            var target = new DesktopNativeRenderTarget(240 * scale, 172 * scale, scale);
            assertEquals(new DesktopWindowBounds(scale, 74 * scale, 136 * scale, 80 * scale),
                    TemplateProjection.panel(target, 360 * scale, scale, -219, -87,
                            220 * scale, 175 * scale, 136 * scale, 80 * scale));
        }
    }

    @Test void framesTheShallowDesignWithoutChangingItsRotationOrUserOffsets() {
        var pose = new Matrix4f().rotateY(0.7f);
        TemplateProjection.frame(pose, BlockPos.ZERO, BlockPos.ZERO.above(), 0, 0, 1);
        var center = new Vector3f(0.5f, 1f, 0.5f).mulPosition(pose);
        assertEquals(0, center.x, 0.0001f);
        assertEquals(0, center.y, 0.0001f);
        assertTrue(center.z < -2);
        assertEquals((float) Math.cos(0.7), pose.m00(), 0.0001f);
        TemplateProjection.frame(pose, BlockPos.ZERO, BlockPos.ZERO.above(), 0.75f, 0.5f, -3);
        var moved = new Vector3f(0.5f, 1f, 0.5f).mulPosition(pose);
        assertEquals(0.75f, moved.x, 0.0001f);
        assertEquals(-0.5f, moved.y, 0.0001f);
        assertEquals(center.z - 4, moved.z, 0.0001f);
    }

    @Test void leavesAlreadyVisibleDesignsUnchanged() {
        var pose = new Matrix4f().translation(1, -1, -3).rotateX(0.8f);
        var original = new Matrix4f(pose);
        TemplateProjection.frame(pose, BlockPos.ZERO, BlockPos.ZERO.south(4), 1, 1, 1);
        assertEquals(original, pose);
    }
}
