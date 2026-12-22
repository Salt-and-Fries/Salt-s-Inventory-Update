package com.salts_inventory_update.compat.nativewindows;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/**
 * Waystones only installs its button on the active vanilla inventory. Bind the same
 * widget and its two callbacks once, without opening a screen or firing global Balm events.
 */
final class WaystoneBindings {
    private static final String ROOT = "net.blay09.mods.waystones.";
    private final Method getActive, getMode, isEnabled, pressed, draw;
    private final Field config, target, x, y, creativeX, creativeY, warpButton;
    private final Constructor<?> button, post;

    static WaystoneBindings bind(Class<?> graphics, boolean balmEvent) {
        try {
            return new WaystoneBindings(graphics, balmEvent);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported Waystones inventory button", failure);
        }
    }

    private WaystoneBindings(Class<?> graphics, boolean balmEvent) throws ReflectiveOperationException {
        var loader = WaystoneBindings.class.getClassLoader();
        var settings = Class.forName(ROOT + "config.WaystonesConfig", false, loader);
        getActive = settings.getMethod("getActive");
        var data = getActive.getReturnType();
        getMode = data.getMethod("getInventoryButtonMode");
        isEnabled = getMode.getReturnType().getMethod("isEnabled");
        config = data.getField("inventoryButton");
        var options = config.getType();
        target = options.getField("inventoryButton");
        // The 1.20.1 settings use warpButtonX/Y. Later releases use inventoryButtonX/Y.
        boolean legacy = Arrays.stream(options.getFields()).anyMatch(f -> f.getName().equals("warpButtonX"));
        String normal = legacy ? "warpButton" : "inventoryButton";
        String creative = legacy ? "creativeWarpButton" : "creativeInventoryButton";
        x = options.getField(normal + "X");
        y = options.getField(normal + "Y");
        creativeX = options.getField(creative + "X");
        creativeY = options.getField(creative + "Y");

        var handler = Class.forName(ROOT + "client.InventoryButtonGuiHandler", false, loader);
        warpButton = handler.getDeclaredField("warpButton");
        warpButton.setAccessible(true);
        button = warpButton.getType().getConstructor(AbstractContainerScreen.class, Button.OnPress.class,
            Supplier.class, Supplier.class, Supplier.class);
        pressed = callback(handler, Minecraft.class, getMode.getReturnType(), Button.class);
        Class<?>[] drawArgs = {Screen.class, graphics, int.class, int.class, float.class};
        if (balmEvent) {
            var event = Class.forName("net.blay09.mods.balm.api.event.client.screen.ScreenDrawEvent$Post", false, loader);
            post = event.getConstructor(drawArgs);
            draw = callback(handler, event);
        } else {
            post = null;
            draw = callback(handler, drawArgs);
        }
    }

    // Callback names are compiler-generated and change between builds. Require a unique exact signature.
    private static Method callback(Class<?> handler, Class<?>... args) throws NoSuchMethodException {
        Method match = null;
        for (Method method : handler.getDeclaredMethods()) {
            if (method.getReturnType() != void.class || !Modifier.isStatic(method.getModifiers())
                    || !Arrays.equals(method.getParameterTypes(), args)) continue;
            if (match != null) throw new NoSuchMethodException("Ambiguous Waystones callback");
            match = method;
        }
        if (match == null) throw new NoSuchMethodException("Missing Waystones callback");
        match.setAccessible(true);
        return match;
    }

    record Options(String target, int x, int y) { }

    Options options(boolean creative) {
        try {
            Object values = config.get(getActive.invoke(null));
            return new Options((String) target.get(values), (creative ? creativeX : x).getInt(values),
                (creative ? creativeY : y).getInt(values));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Waystones button settings", failure);
        }
    }

    Object enabledMode() {
        try {
            Object mode = getMode.invoke(getActive.invoke(null));
            return (boolean) isEnabled.invoke(mode) ? mode : null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Waystones button mode", failure);
        }
    }

    Button create(InventoryScreen parent, Minecraft mc, Object mode, Supplier<Integer> x, Supplier<Integer> y) {
        Button.OnPress click = source -> {
            try {
                pressed.invoke(null, mc, mode, source);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Waystones inventory action failed", failure);
            }
        };
        try {
            return (Button) button.newInstance(parent, click, (Supplier<Boolean>) () -> true, x, y);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create Waystones button", failure);
        }
    }

    void tooltip(Button widget, InventoryScreen parent, Object graphics, int x, int y) {
        // Waystones' draw callback consults one static widget. Scope that binding strictly
        // to the render thread callback, including on a failed draw or a re-entrant close.
        try {
            Object previous = warpButton.get(null);
            warpButton.set(null, widget);
            try {
                if (post == null) draw.invoke(null, parent, graphics, x, y, 0f);
                else draw.invoke(null, post.newInstance(parent, graphics, x, y, 0f));
            } finally {
                warpButton.set(null, previous);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot draw Waystones button tooltip", failure);
        }
    }
}
