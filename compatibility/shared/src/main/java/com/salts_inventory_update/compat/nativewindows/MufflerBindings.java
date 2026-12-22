package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.AbstractWidget;

/** ESM shares a widget and read API. Its loaders persist right-drags differently. */
final class MufflerBindings {
    private static final String ROOT = "com.leobeliik.extremesoundmuffler.";
    private final Constructor<? extends AbstractWidget> button;
    private final Field hold;
    private final Method config;
    private final Mode survival, creative;
    private final Method update;
    private final Constructor<?> serializer;

    static MufflerBindings bind(boolean legacy) {
        try {
            return new MufflerBindings(legacy);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported Extreme Sound Muffler inventory button", failure);
        }
    }

    private MufflerBindings(boolean legacy) throws ReflectiveOperationException {
        boolean fabric = DesktopEnvironment.isModLoaded("fabricloader");
        ClassLoader loader = getClass().getClassLoader();
        String platform = fabric ? "FabricConfig" : legacy ? "ForgeConfig" : "NeoForgeConfig";
        var writer = Class.forName(ROOT + platform, false, loader);
        var type = Class.forName(ROOT + "gui.buttons." + (legacy ? "InvButton" : "ESMInv"), false, loader);
        button = type.asSubclass(AbstractWidget.class).getConstructor(int.class, int.class);
        hold = type.getField("hold");
        config = Class.forName(ROOT + "CommonConfig", false, loader).getMethod("get");
        survival = Mode.bind(false, config.getReturnType(), writer, fabric || legacy);
        creative = Mode.bind(true, config.getReturnType(), writer, fabric || legacy);
        if (fabric) {
            var codec = Class.forName("io.github.fablabsmc.fablabs.api.fiber.v1.serialization.JanksonValueSerializer",
                false, loader);
            serializer = codec.getConstructor(boolean.class);
            update = setter(writer, "updateConfig", codec);
        } else {
            update = null;
            serializer = null;
        }
    }

    private static Method setter(Class<?> writer, String name, Class<?>... types) throws NoSuchMethodException {
        Method result = writer.getDeclaredMethod(name, types);
        result.setAccessible(true);
        return result;
    }

    private record Mode(Method disabled, Method x, Method y, Method setX, Method setY) {
        static Mode bind(boolean creative, Class<?> data, Class<?> writer, boolean split) throws NoSuchMethodException {
            String read = creative ? "creativeInvButton" : "invButton";
            String write = creative ? "setCreativeInvButton" : "setInvButton";
            return new Mode(data.getMethod(creative ? "disableCreativeInventoryButton" : "disableInventoryButton"),
                data.getMethod(read + "Horizontal"), data.getMethod(read + "Vertical"),
                split ? setter(writer, write + "Horizontal", int.class)
                    : setter(writer, write + "Horizontal", int.class, int.class),
                split ? setter(writer, write + "Vertical", int.class) : null);
        }

        Settings read(Object data) throws ReflectiveOperationException {
            return new Settings((Supplier<?>) disabled.invoke(data), (Supplier<?>) x.invoke(data), (Supplier<?>) y.invoke(data));
        }
    }

    /** Suppliers read live config values, including client option reloads. */
    record Settings(Supplier<?> disabled, Supplier<?> x, Supplier<?> y) {
        boolean enabled() { return !(boolean) disabled.get(); }
        int left() { return (int) x.get(); }
        int top() { return (int) y.get(); }
    }

    Settings settings(boolean creativeMode) {
        try {
            return (creativeMode ? creative : survival).read(config.invoke(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Extreme Sound Muffler settings", failure);
        }
    }

    AbstractWidget create() {
        try {
            return button.newInstance(0, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create Extreme Sound Muffler button", failure);
        }
    }

    void hold(AbstractWidget widget, boolean dragging) {
        try {
            hold.setBoolean(widget, dragging);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot update Extreme Sound Muffler drag state", failure);
        }
    }

    void save(boolean creativeMode, int x, int y) {
        Mode mode = creativeMode ? creative : survival;
        try {
            if (mode.setY == null) {
                mode.setX.invoke(null, x, y);
            } else {
                mode.setX.invoke(null, x);
                mode.setY.invoke(null, y);
                if (update != null) update.invoke(null, serializer.newInstance(false));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot save Extreme Sound Muffler button position", failure);
        }
    }
}
