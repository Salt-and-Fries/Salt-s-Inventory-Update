package org.siu.fixture;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Independent observations of Advanced AE's live input widget and server tank. */
public final class ReactionChamberFixture {
    private ReactionChamberFixture() {}

    public static AbstractWidget input(Screen screen) {
        return (AbstractWidget) field(screen, "inputSlot");
    }

    public static boolean hasGauges(Screen screen) {
        var input = input(screen);
        var output = (AbstractWidget) field(screen, "outputSlot");
        return input != output && input.visible && output.visible
                && screen.children().contains(input) && screen.children().contains(output);
    }

    public static boolean clientAmount(Screen screen, int expected) {
        var fluid = field(input(screen), "content");
        try {
            return (int) fluid.getClass().getMethod("getAmount").invoke(fluid) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Reaction Chamber gauge", failure);
        }
    }

    public static boolean serverAmount(AbstractContainerMenu menu, int expected) {
        try {
            var getter = menu.getClass().getMethod("getTank");
            var tank = getter.invoke(menu);
            var stack = getter.getReturnType().getMethod("getStack", int.class);
            var input = stack.invoke(tank, 1);
            long amount = input == null ? 0 : ((Number) input.getClass().getMethod("amount").invoke(input)).longValue();
            return amount == expected && stack.invoke(tank, 0) == null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Reaction Chamber tank", failure);
        }
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Reaction Chamber field " + name, failure);
        }
    }
}
