package org.siu.fixture;

import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The Processing Pattern input editor saves the amount and allowed tags separately. */
public enum RefinedAlternatives {
    CANCEL("cancel", 4, false, true),
    SELECT("select", 7, false, true),
    RETAIN("retain", 3, true, true),
    CLEAR("clear", 2, true, false),
    PLAIN("plain", 5, false, false);

    private static final String TAG = "minecraft:sand";
    public static final int INPUT = 52;
    public final String label;
    private final int amount;
    private final boolean initial;
    private final boolean selected;

    RefinedAlternatives(String action, int amount, boolean initial, boolean selected) {
        this.label = "rs-alternative-" + action;
        this.amount = amount;
        this.initial = initial;
        this.selected = selected;
    }

    /** The original has no SIU recipe browser. Seed the same sand-to-glass ghost recipe. */
    public static void prepareOriginal(AbstractContainerMenu menu) {
        try {
            var input = menu.getSlot(INPUT);
            var type = input.getClass();
            var isInput = type.getDeclaredMethod("isInput");
            isInput.setAccessible(true);
            var change = type.getMethod("change", ItemStack.class, boolean.class);
            change.invoke(input, new ItemStack(Items.SAND), false);
            for (var slot : menu.slots) {
                if (!type.isInstance(slot) || (boolean) isInput.invoke(slot)) continue;
                change.invoke(slot, new ItemStack(Items.GLASS), false);
                return;
            }
            throw new IllegalStateException("Missing Processing Pattern output");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot seed the original processing recipe", failure);
        }
    }

    public static boolean opened(Screen screen) {
        return screen instanceof AbstractContainerScreen<?> view
                && view.getClass().getSimpleName().equals("AlternativesScreen") && view.getMenu().containerId == 0;
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (var field : type.getDeclaredFields()) {
                if (!field.getName().equals(name)) continue;
                field.setAccessible(true);
                return field.get(owner);
            }
        }
        throw new NoSuchFieldException(name);
    }

    public void edit(Screen screen, String version, BiConsumer<Integer, Integer> click) {
        try {
            var quantity = (EditBox) field(screen, "amountField");
            var search = (EditBox) field(screen, "searchField");
            boolean classic = CreativeInput.classic(version);
            CreativeInput.replace(screen, quantity, Integer.toString(amount), classic);
            click.accept(search.getX() + 3, search.getY() + 3);
            CreativeInput.replace(screen, search, TAG, classic);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit Processing Pattern", failure);
        }
    }

    public void choose(Screen screen, BiConsumer<Integer, Integer> click) {
        try {
            var menu = ((AbstractContainerScreen<?>) screen).getMenu();
            var choices = (List<?>) field(menu, "alternatives");
            var buttons = (List<?>) field(screen, "alternativeCheckboxes");
            for (int i = 0; i < choices.size(); i++) {
                var entry = choices.get(i);
                var id = entry.getClass().getDeclaredMethod("getId");
                id.setAccessible(true);
                if (!TAG.equals(id.invoke(entry).toString())) continue;
                var button = (AbstractWidget) buttons.get(i);
                var checked = button.getClass().getMethod("isSelected");
                if (!button.visible || !button.active || (boolean) checked.invoke(button) != initial)
                    throw new IllegalStateException("Wrong initial tag on " + label);
                if (initial != selected) click.accept(button.getX() + 3, button.getY() + 3);
                if ((boolean) checked.invoke(button) != selected)
                    throw new IllegalStateException("Checkbox ignored " + label);
                return;
            }
            throw new IllegalStateException("Missing " + TAG + " on " + label);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Processing Pattern alternatives", failure);
        }
    }

    public void finish(Screen screen, String version, BiConsumer<Integer, Integer> click) {
        if (this == CANCEL) {
            CreativeInput.tap(screen, 256, CreativeInput.classic(version));
            return;
        }
        try {
            var button = (AbstractWidget) field(screen, "confirmButton");
            click.accept(button.getX() + 4, button.getY() + 4);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Processing Pattern confirmation", failure);
        }
    }

    public boolean amountMatches(AbstractContainerMenu menu) {
        return amount(menu) == (this == CANCEL ? 1 : amount);
    }

    public static long amount(AbstractContainerMenu menu) {
        try {
            var slot = menu.getSlot(INPUT);
            return (long) slot.getClass().getMethod("getAmount").invoke(slot);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Processing Pattern amount", failure);
        }
    }

    public boolean tagsMatch(AbstractContainerMenu menu) {
        try {
            var method = menu.getClass().getDeclaredMethod("getAllowedAlternatives", int.class);
            method.setAccessible(true);
            var ids = (Set<?>) method.invoke(menu, 0);
            return this != CANCEL && selected
                    ? ids.size() == 1 && TAG.equals(ids.iterator().next().toString()) : ids.isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Processing Pattern alternatives", failure);
        }
    }
}
