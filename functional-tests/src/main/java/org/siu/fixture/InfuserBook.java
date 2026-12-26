package org.siu.fixture;

import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Exercise the publisher's Mysterious Totem recipe with all ingredients missing. */
public final class InfuserBook {
    public static final String GRANT = "recipe give @a undergarden:denizen_totem_infusing";
    public static final String QUERY = "totem";

    private InfuserBook() {}

    private static Object read(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException inherited) {
                continue;
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Cannot inspect " + name, failure);
            }
        }
        throw new IllegalStateException("Missing " + name + " on " + owner.getClass());
    }

    public static Object book(Object screen) {
        return read(screen, "recipeBookComponent");
    }

    public static boolean open(Object book) {
        return (boolean) read(book, "visible");
    }

    public static EditBox search(Object book) {
        return (EditBox) read(book, "searchBox");
    }

    public static AbstractWidget recipe(Object book) {
        var buttons = (List<?>) read(read(book, "recipeBookPage"), "buttons");
        for (var element : buttons) {
            var button = (AbstractWidget) element;
            if (button.visible && button.active) return button;
        }
        return null;
    }

    public static boolean empty(AbstractContainerMenu menu) {
        for (int i = 0; i < 4; i++) if (menu.getSlot(i).hasItem()) return false;
        return menu.getCarried().isEmpty();
    }

    public static boolean preview(Object book, String version, AbstractContainerMenu menu) {
        if (!empty(menu)) return false;
        if (version.equals("1.21.1")) {
            var ingredients = (List<?>) read(read(book, "ghostRecipe"), "ingredients");
            return ingredients.size() == 3;
        }
        var ingredients = (Map<?, ?>) read(read(book, "ghostSlots"), "ingredients");
        return ingredients.size() == 3 && ingredients.containsKey(menu.getSlot(0))
            && ingredients.containsKey(menu.getSlot(2)) && ingredients.containsKey(menu.getSlot(3));
    }
}
