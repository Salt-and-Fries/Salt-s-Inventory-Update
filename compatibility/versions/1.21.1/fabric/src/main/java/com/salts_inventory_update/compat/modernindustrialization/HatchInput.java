package com.salts_inventory_update.compat.modernindustrialization;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;

/**
 * Overdrive listens to NeoForge screen events, which see the desktop instead of
 * the embedded machine. Resolve the hit against the committed layout and call
 * its own actions in the matching menu's input scope. No global event replay.
 */
final class HatchInput {
    private static final String PACKAGE = "dev.wp.industrialization_overdrive.machines.guicomponents.mehatch.";
    private static final String INPUT = PACKAGE + "MEHatchScreenInput";
    private static final String INTERVAL = PACKAGE + "MEHatchGuiClient$IntervalField";

    private HatchInput() {}

    private static DesktopNativeView.Widget interval(DesktopNativeContext<?, ?> owner) {
        for (var widget : owner.nativeView().widgets())
            if (widget.visible() && widget.type().equals(INTERVAL)) return widget;
        return null;
    }

    private static Slot channel(DesktopNativeContext<?, ?> owner, double x, double y) {
        for (var cell : owner.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), x, y)) continue;
            var slot = owner.menuSlot(cell.menuSlotId());
            if (slot != null && slot.getClass().getName().equals(PACKAGE + "MEHatchConfigSlot")
                    && (boolean) invoke("isEditableCell", Slot.class, slot)) return slot;
        }
        return null;
    }

    static boolean scroll(DesktopNativeContext<?, ?> owner, double x, double y, double amount, boolean shift) {
        var field = interval(owner);
        if (field == null || amount == 0) return false;
        var point = owner.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        if (DesktopNativeRegion.contains(field.bounds(), point.x(), point.y())) {
            return owner.runNativeAction(screen -> {
                Object input = invoke("intervalField", Screen.class, screen);
                try {
                    input.getClass().getMethod("adjust", int.class).invoke(input, (amount > 0 ? 1 : -1) * (shift ? 20 : 1));
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Overdrive interval control", failure);
                }
            });
        }
        Slot slot = channel(owner, point.x(), point.y());
        return slot != null && owner.runNativeAction(screen ->
                ModernIndustrializationClient.invoke(INPUT, "scrollAmount", screen, slot, amount));
    }

    static boolean click(DesktopNativeContext<?, ?> owner, MouseButtonEvent event) {
        var field = interval(owner);
        if (field == null) return false;
        var point = owner.nativeSourceAt(event.x(), event.y()).orElse(null);
        if (point == null || DesktopNativeRegion.contains(field.bounds(), point.x(), point.y())) return false;
        boolean pick = owner.minecraft().options.keyPickItem.matchesMouse(event.button());
        Slot slot = pick ? channel(owner, point.x(), point.y()) : null;
        return owner.runNativeAction(screen -> {
            if (focused(screen)) screen.setFocused(null);
            if (slot != null) ModernIndustrializationClient.invoke(INPUT, "openAmountEditor", screen, slot);
        }) && slot != null;
    }

    static boolean key(DesktopNativeContext<?, ?> owner, KeyEvent event) {
        if (interval(owner) == null || event.key() == 256) return false;
        boolean[] handled = {false};
        owner.runNativeAction(screen -> {
            if (focused(screen)) {
                if (event.key() == 257 || event.key() == 335) screen.setFocused(null);
                else screen.getFocused().keyPressed(event.key(), event.scancode(), event.modifiers());
                handled[0] = true;
            } else if (owner.minecraft().options.keyPickItem.matches(event.key(), event.scancode())) {
                Object slot = invoke("hoveredEditableCell", Screen.class, screen);
                if (slot != null) {
                    ModernIndustrializationClient.invoke(INPUT, "openAmountEditor", screen, slot);
                    handled[0] = true;
                }
            }
        });
        return handled[0];
    }

    private static boolean focused(Screen screen) {
        var widget = screen.getFocused();
        return widget != null && widget.getClass().getName().equals(INTERVAL) && widget.isFocused();
    }

    private static Object invoke(String method, Class<?> parameter, Object value) {
        try {
            var action = Class.forName(INPUT).getDeclaredMethod(method, parameter);
            action.setAccessible(true);
            return action.invoke(null, value);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Overdrive hatch input " + method, failure);
        }
    }
}
