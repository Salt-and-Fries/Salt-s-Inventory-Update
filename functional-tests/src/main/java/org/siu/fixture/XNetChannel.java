package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Exercise the XNet side strip and its separately positioned channel editor. */
public enum XNetChannel {
    SELECT("select"), CREATE("create"), NAME("name"), DISABLE("disable"), ENABLE("enable");

    public final String frame;

    XNetChannel(String action) {
        frame = "rf-controller-" + action;
    }

    public Point target(Object gui) {
        // controller.gui extends 80 pixels left of the 256-pixel menu.
        if (this == SELECT) return new Point(-33, 29);
        if (this == CREATE) return new Point(216, 14);
        // XNet sizes the label before these controls using the active font.
        var panel = field(gui, "channelEditPanel");
        var children = (List<?>) read(panel, "getChildren");
        String type = this == NAME ? "TextField" : "ToggleButton";
        var child = children.stream().filter(it -> it.getClass().getSimpleName().equals(type)).findFirst().orElseThrow();
        var area = (Rectangle) read(child, "getBounds");
        var parent = (Rectangle) read(panel, "getBounds");
        return new Point(parent.x - 80 + area.x + area.width / 2, parent.y + area.y + area.height / 2);
    }

    /** McJtyLib intercepts focused input before vanilla Screen dispatch. The
     * reference harness calls that handler. The desktop must route it itself. */
    public void typeReference(Screen screen) {
        if (this != NAME) return;
        var window = read(screen, "getWindow");
        var manager = read(window, "getWindowManager");
        var focus = read(manager == null ? window : manager, "getTextFocus");
        if (focus == null || !focus.getClass().getSimpleName().equals("TextField"))
            throw new IllegalStateException("Missing XNet channel focus");
        try {
            var typed = screen.getClass().getMethod("charTypedFromEvent", char.class);
            for (char ch : "salt".toCharArray()) typed.invoke(screen, ch);
            screen.getClass().getMethod("keyTypedFromEvent", int.class, int.class)
                    .invoke(screen, InputConstants.KEY_RETURN, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing McJtyLib input receiver", failure);
        }
    }

    public void type(Screen screen, String minecraft) {
        if (this == NAME) {
            boolean classic = minecraft.startsWith("1.");
            CreativeInput.type(screen, "salt", classic);
            CreativeInput.tap(screen, InputConstants.KEY_RETURN, classic);
        }
    }

    public boolean displayed(Object gui) {
        if (!Integer.valueOf(0).equals(field(gui, "showingChannel"))) return false;
        Object channels = field(read(gui, "getController"), "clientChannels");
        return channels instanceof List<?> list && matches(list, false);
    }

    public boolean saved(Level level, BlockPos pos) {
        Object channels = read(level.getBlockEntity(pos), "getChannels");
        // Forge has nullable array cells. Newer server releases use a sentinel.
        return channels instanceof Object[] array ? matches(Arrays.asList(array), false)
                : matches((List<?>) channels, true);
    }

    private boolean matches(List<?> channels, boolean sentinel) {
        if (channels.size() != 8) return false;
        for (int i = 0; i < channels.size(); i++) {
            var channel = channels.get(i);
            boolean empty = channel == null || sentinel && (boolean) read(channel, "isEmpty");
            if (i != 0 || this == SELECT) {
                if (!empty) return false;
            } else if (empty || (boolean) read(channel, "isEnabled") != (this != DISABLE)
                    || this != CREATE && !"salt".equals(read(channel, "getChannelName"))) {
                return false;
            }
        }
        return true;
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing XNet field " + name, failure);
        }
    }

    private static Object read(Object owner, String method) {
        try {
            return owner.getClass().getMethod(method).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing XNet reader " + method, failure);
        }
    }
}
