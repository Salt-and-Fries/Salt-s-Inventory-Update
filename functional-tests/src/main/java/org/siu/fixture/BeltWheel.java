package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;

/** Observe Tool Belt's actual radial selection on the isolated reference client. */
public final class BeltWheel {
    private BeltWheel() {}

    public static void hold(boolean down) {
        try {
            HostedInput.hold(InputConstants.getKey("key.keyboard.r").getValue(), down);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change the hosted Tool Belt key state", failure);
        }
    }

    private static Object menu(Screen screen) throws ReflectiveOperationException {
        var field = screen.getClass().getDeclaredField("menu");
        field.setAccessible(true);
        return field.get(screen);
    }

    public static int offset(Screen screen) {
        try {
            var menu = menu(screen);
            return Math.round(menu.getClass().getField("itemRadius").getFloat(menu) * 0.7f);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot measure the Tool Belt wheel", failure);
        }
    }

    public static boolean selected(Screen screen) {
        try {
            var menu = menu(screen);
            return (boolean) menu.getClass().getMethod("isReady").invoke(menu)
                    && menu.getClass().getMethod("getHoveredItem").invoke(menu) != null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the selected Tool Belt wedge", failure);
        }
    }
}
