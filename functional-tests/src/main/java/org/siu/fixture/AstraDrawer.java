package org.siu.fixture;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Exercise the publisher's six-sided energy configuration and reset on two drawer geometries. */
public enum AstraDrawer {
    COAL("ada-coal_generator", "ada", 119, 106, 1, "PUSH", "PULL"),
    SENSOR("gis-rocket_sensor", "gis", 140, 200, 0, "NONE", "PUSH");

    public final String owner, gear, face, reset;
    public final int gearX, top;
    private final int port;
    private final String initial, changed;

    AstraDrawer(String owner, String prefix, int gearX, int top, int port, String initial, String changed) {
        this.owner = owner;
        this.gear = prefix + "-gear";
        this.face = prefix + "-face";
        this.reset = prefix + "-reset";
        this.gearX = gearX;
        this.top = top;
        this.port = port;
        this.initial = initial;
        this.changed = changed;
    }

    public Object entry(AbstractContainerMenu menu) {
        try {
            var machine = menu.getClass().getMethod("getEntity").invoke(menu);
            var entries = (List<?>) machine.getClass().getMethod("getSideConfig").invoke(machine);
            return entries.get(port);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing energy port " + owner, failure);
        }
    }

    public static void refresh(AbstractContainerMenu menu) {
        try {
            var machine = (net.minecraft.world.level.block.entity.BlockEntity) menu.getClass().getMethod("getEntity").invoke(menu);
            var state = machine.getBlockState();
            machine.getLevel().sendBlockUpdated(machine.getBlockPos(), state, state, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not refresh the open machine", failure);
        }
    }

    public boolean energy(AbstractContainerMenu menu, boolean edited) {
        return energy(menu, edited ? changed : initial);
    }

    public boolean energy(AbstractContainerMenu menu, String topMode) {
        try {
            var entry = entry(menu);
            var get = entry.getClass().getMethod("get", Direction.class);
            for (var side : Direction.values()) {
                var setting = (Enum<?>) get.invoke(entry, side);
                if (!setting.name().equals(side == Direction.UP ? topMode : initial)) return false;
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing energy side configuration " + owner, failure);
        }
    }

    public static boolean active(Object screen) {
        try {
            var widget = screen.getClass().getMethod("getSideConfigWidget").invoke(screen);
            var active = widget.getClass().getSuperclass().getDeclaredField("active");
            active.setAccessible(true);
            return active.getBoolean(widget);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing side configuration state", failure);
        }
    }

    public static boolean selected(Object screen, int port) {
        try {
            var widget = screen.getClass().getMethod("getSideConfigWidget").invoke(screen);
            return active(screen) && (int) widget.getClass().getMethod("getIndex").invoke(widget) == port;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing side configuration drawer", failure);
        }
    }
}
