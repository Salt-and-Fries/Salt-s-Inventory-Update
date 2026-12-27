package org.siu.fixture;

import static org.siu.fixture.IndustrialRoute.field;
import static org.siu.fixture.IndustrialStructure.read;

import java.util.function.Predicate;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Exercise the publisher's real input gestures on the emptied, powered furnace. */
final class FurnaceControls {
    private final IndustrialRoute route;
    private final boolean legacy;

    private FurnaceControls(IndustrialRoute route, boolean legacy) {
        this.route = route;
        this.legacy = legacy;
    }

    static void visit(IndustrialRoute route, boolean legacy) {
        var ui = new FurnaceControls(route, legacy);
        ui.extraction(true);
        ui.extraction(false);
        ui.lock("mode", () -> route.header(14, false), true, false, false);
        ui.lock("input", () -> route.press(IndustrialRoute.input(route.active()), false), true, true, false);
        ui.lock("done", () -> route.header(14, false), false, true, false);
        ui.lock("all", () -> route.header(14, true), false, true, true);
        ui.lock("unlocked", () -> route.header(14, true), false, false, false);
        route.step("mi-furnace-hover", () -> {
            Slot slot = IndustrialRoute.input(route.active());
            route.hover(slot.x + 8, slot.y + 8);
        }, () -> capacity(route.active()) == 64, () -> {});
        ui.wheel(-1, false, 63);
        ui.wheel(-1, true, 55);
        ui.wheel(1, true, 63);
        ui.wheel(1, false, 64);
    }

    private void extraction(boolean enabled) {
        String label = enabled ? "mi-furnace-extract" : "mi-furnace-off";
        route.step(label, () -> route.control(140, 14, false), () -> {
            Object part = IndustrialRoute.component(route.active(), "AutoExtractClient");
            return (legacy ? ((boolean[]) field(part, "extractStatus"))[0]
                    : (boolean) field(field(part, "data"), "extractItems")) == enabled;
        }, () -> { if (enabled) route.capture(label); });
        verify(label, menu -> (boolean) field(field(field(menu, "blockEntity"), "orientation"), "extractItems") == enabled);
    }

    private void lock(String name, Runnable action, boolean mode, boolean input, boolean output) {
        String label = "mi-furnace-" + name;
        Predicate<AbstractContainerMenu> expected = menu -> (boolean) field(menu, "lockingMode") == mode
                && locked(menu, false) == input && locked(menu, true) == output;
        route.step(label, action, () -> expected.test(route.active()), () -> {
            if (mode && input || output) route.capture(label);
        });
        verify(label, expected);
    }

    private static boolean locked(AbstractContainerMenu menu, boolean output) {
        return (boolean) read(read(IndustrialRoute.cell(menu, false, output), "getConfStack"), "isPlayerLocked");
    }

    private void wheel(int delta, boolean shift, int amount) {
        String label = "mi-furnace-" + (delta < 0 ? "lower" : "raise") + amount;
        route.step(label, () -> {
            var slot = IndustrialRoute.input(route.active());
            if (shift) HostedInput.modified("SHIFT", () -> route.wheel(slot, delta));
            else route.wheel(slot, delta);
        }, () -> capacity(route.active()) == amount, () -> { if (amount == 55) route.capture(label); });
        verify(label, menu -> capacity(menu) == amount);
    }

    private static int capacity(AbstractContainerMenu menu) {
        return (int) read(read(IndustrialRoute.input(menu), "getConfStack"), "getAdjustedCapacity");
    }

    private void verify(String label, Predicate<AbstractContainerMenu> state) {
        route.step(label + "-server", () -> route.server(player -> {
            var menu = route.authoritative(player);
            if (!state.test(menu) || !menu.getCarried().isEmpty() || IndustrialRoute.input(menu).hasItem()
                    || IndustrialRoute.cell(menu, false, true).hasItem())
                throw new IllegalStateException("Unexpected furnace state after " + label);
        }), route::done, () -> {});
    }
}
