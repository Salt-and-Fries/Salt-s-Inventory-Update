package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;

/** Exercise ExpandedAE's four overlaid grids through both toolbar arrows. */
public record GigaProviderFixture(int from, int to) {
    public static final List<GigaProviderFixture> TURNS = List.of(
            new GigaProviderFixture(0, 1), new GigaProviderFixture(1, 2), new GigaProviderFixture(2, 3),
            new GigaProviderFixture(3, 2), new GigaProviderFixture(2, 1), new GigaProviderFixture(1, 0));

    public String label() {
        return "ae2-giga-" + (from < to ? "next-" : "prev-") + to;
    }

    public void press(Screen view, BiConsumer<Integer, Integer> click) {
        var button = button(view, from < to);
        if (!button.active || !button.visible) throw new IllegalStateException("Disabled arrow " + label());
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    private static AbstractWidget button(Screen view, boolean next) {
        try {
            var field = view.getClass().getDeclaredField(next ? "nextPageButton" : "prevPageButton");
            field.setAccessible(true);
            return (AbstractWidget) field.get(view);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate Giga Pattern Provider arrow", failure);
        }
    }

    public boolean page(Object menu) {
        try {
            return (int) menu.getClass().getMethod("getCurrentPage").invoke(menu) == to;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Giga Pattern Provider page", failure);
        }
    }

    public boolean ready(Screen view, Object menu) {
        // ExpandedAE hides each end stop in updateBeforeRender. The underlying
        // widget stays active even while invisible, so check both properties.
        if (!page(menu) || button(view, true).visible != (to < 3) || button(view, false).visible != (to > 0)) return false;
        var slots = slots(menu);
        for (int i = 0; i < slots.length; i++) {
            if (slots[i].isActive() != (i / 72 == to)) return false;
        }
        return true;
    }

    public static Slot[] slots(Object menu) {
        try {
            var grid = (Slot[]) menu.getClass().getMethod("eae$getSpecialSlots").invoke(menu);
            if (grid.length != 288) throw new IllegalStateException("Expected four 72-slot grids");
            return grid;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot identify Giga Pattern Provider grids", failure);
        }
    }
}
