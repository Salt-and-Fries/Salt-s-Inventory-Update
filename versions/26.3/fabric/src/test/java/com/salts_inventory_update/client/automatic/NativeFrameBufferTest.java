package com.salts_inventory_update.client.automatic;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NativeFrameBufferTest {
    @Test void returningFromScriptFocusClipsTheExteriorFileRailAndItsChildren() {
        var viewport = NativeFrameBuffer.viewport(1280, 900, 2);
        var rail = NativeFrameBuffer.intersect(new ScreenRectangle(-55, 5, 79, 240), viewport);
        assertEquals(new ScreenRectangle(0, 5, 24, 240), rail);
        var transform = new Matrix3x2f().translate(-55, 5);
        assertEquals(new ScreenRectangle(0, 15, 10, 20),
            NativeFrameBuffer.clip(new ScreenRectangle(45, 10, 20, 20), transform, rail));
        assertEquals(ScreenRectangle.empty(),
            NativeFrameBuffer.clip(new ScreenRectangle(0, 10, 20, 20), transform, rail));
    }

    @Test void rightAndBottomScissorsFitThePhysicalPixelsAtOddResolutions() {
        var viewport = NativeFrameBuffer.viewport(1281, 901, 2);
        assertEquals(new ScreenRectangle(620, 435, 20, 15),
            NativeFrameBuffer.intersect(new ScreenRectangle(620, 435, 21, 16), viewport));
    }
}
