package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativePicturePlacementTest {
    private static final DesktopNativePicture<Picture> ABSOLUTE = (area, clip) -> new Picture(0, area, clip);

    @Test void transformsLocalPictureBeforeApplyingNativeAndHostClips() {
        var adapter = new DesktopNativePicture<Picture>() {
            @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
                return raw.transformMaxBounds(new Matrix3x2f().translate(150, 90));
            }
            @Override public Picture moveDesktopPicture(ScreenRectangle area, ScreenRectangle clip) {
                return new Picture(0, area, clip);
            }
        };
        var placement = NativePicturePlacement.place(adapter, 5, 4, 75, 74, new ScreenRectangle(150, 90, 50, 50),
            new Matrix3x2f().translate(-100, -60), new ScreenRectangle(60, 30, 90, 90));
        assertEquals(new ScreenRectangle(55, 34, 70, 70), placement.area());
        assertEquals(new ScreenRectangle(60, 34, 40, 46), placement.scissor());
    }

    private record Picture(int rotation, ScreenRectangle area, ScreenRectangle clip)
            implements DesktopNativePicture<Picture> {
        @Override public Picture moveDesktopPicture(ScreenRectangle area, ScreenRectangle clip) {
            return new Picture(rotation, area, clip);
        }
    }

    @Test void preservesFullPictureAndClipsToBothSourceAndHost() {
        var area = new ScreenRectangle(20, 10, 80, 100);
        var scissor = new ScreenRectangle(30, 10, 70, 90);
        var placement = NativePicturePlacement.place(ABSOLUTE, 20, 10, 100, 110, scissor,
            new Matrix3x2f().translate(-20, 40).scale(2), new ScreenRectangle(0, 70, 70, 300));
        var picture = (Picture) placement.move(new Picture(45, area, scissor));
        assertEquals(45, picture.rotation());
        assertEquals(new ScreenRectangle(20, 60, 160, 200), picture.area());
        assertEquals(new ScreenRectangle(40, 70, 30, 170), picture.clip());
        placement.validate(20, 60, 180, 260, picture.clip());
        assertThrows(IllegalArgumentException.class, () -> placement.validate(20, 60, 180, 260, area));
        assertThrows(IllegalArgumentException.class, () -> placement.validate(20, 60, 179, 260, picture.clip()));
        assertThrows(IllegalArgumentException.class, () -> placement.move((dest, clip) -> new Object()));
    }

    @Test void ignoresDegenerateAndFullyClippedPictures() {
        var transform = new Matrix3x2f();
        var host = new ScreenRectangle(0, 0, 80, 100);
        assertNull(NativePicturePlacement.place(ABSOLUTE, 4, 1, 4, 30, null, transform, host));
        assertNull(NativePicturePlacement.place(ABSOLUTE, 80, 50, 90, 70, null, transform, host));
        assertNull(NativePicturePlacement.place(ABSOLUTE, 4, 1, 12, 30,
            new ScreenRectangle(20, 1, 60, 90), transform, host));
        assertEquals(host, NativePicturePlacement.place(ABSOLUTE, 0, 0, 80, 100, null, transform, host).scissor());
    }
}
