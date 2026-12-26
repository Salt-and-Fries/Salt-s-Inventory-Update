package org.siu.fixture;

import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Both machines place the book at (5, 34), but grant and paint different recipes. */
public enum HostRecipeBook {
    INFUSER("infuser-book", "undergarden:denizen_totem_infusing", "totem", 4),
    SOUP("soup-book", "farmersdelight:cooking/beetroot_soup", "beetroot soup", 9),
    POT("pot-book", "farmersdelight:cooking/cooked_rice", "cooked rice", 9);

    public final String label;
    public final String grant;
    public final String query;
    private final int slots;

    HostRecipeBook(String label, String recipe, String query, int slots) {
        this.label = label;
        this.grant = "recipe give @a " + recipe;
        this.query = query;
        this.slots = slots;
    }

    public boolean special(String version) {
        return this == INFUSER && version.equals("1.21.1");
    }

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
        return recipe(book, false);
    }

    static AbstractWidget recipe(Object book, boolean craftableOnly) {
        var buttons = (List<?>) read(read(book, "recipeBookPage"), "buttons");
        for (var element : buttons) {
            var button = (AbstractWidget) element;
            if (button.visible && button.active
                    && (!craftableOnly || ((RecipeButton) button).getCollection().hasCraftable())) return button;
        }
        return null;
    }

    public boolean empty(AbstractContainerMenu menu) {
        for (int i = 0; i < slots; i++) if (menu.getSlot(i).hasItem()) return false;
        return menu.getCarried().isEmpty();
    }

    /** The 0.9.7 conversion implements InfusingRecipe.isSpecial(), so vanilla cannot unlock its button. */
    public static void requireSpecial(net.minecraft.server.MinecraftServer server) {
        try {
            var id = Class.forName("net.minecraft.resources.ResourceLocation");
            var target = id.getMethod("parse", String.class).invoke(null, "undergarden:denizen_totem_infusing");
            var manager = net.minecraft.server.MinecraftServer.class.getMethod("getRecipeManager").invoke(server);
            var found = (java.util.Optional<?>) manager.getClass().getMethod("byKey", id).invoke(manager, target);
            var holder = found.orElseThrow();
            var recipe = holder.getClass().getMethod("value").invoke(holder);
            if (!recipe.getClass().getSimpleName().equals("InfuserConversionRecipe")
                    || !(boolean) recipe.getClass().getMethod("isSpecial").invoke(recipe))
                throw new IllegalStateException("Infuser conversion is now eligible for recipe book selection");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect 1.21.1 Infuser conversion", failure);
        }
    }

    public boolean preview(Object book, AbstractContainerMenu menu, String version) {
        if (!empty(menu)) return false;
        if (this == POT && CreativeInput.classic(version))
            return ((List<?>) read(read(book, "ghostRecipe"), "ingredients")).size() == 3;
        var ingredients = (Map<?, ?>) read(read(book, "ghostSlots"), "ingredients");
        if (this == SOUP) return ingredients.size() == 5 && ingredients.keySet().containsAll(List.of(
                menu.getSlot(0), menu.getSlot(1), menu.getSlot(2), menu.getSlot(6), menu.getSlot(7)));
        // Classic recipes infer the bowl from the meal's crafting remainder. Refabricated
        // RecipeDisplay only ghosts an explicit container, absent in the cooked rice JSON.
        if (this == POT) return ingredients.size() == 2 && ingredients.containsKey(menu.getSlot(0))
                && ingredients.containsKey(menu.getSlot(6));
        return ingredients.size() == 3 && ingredients.containsKey(menu.getSlot(0))
            && ingredients.containsKey(menu.getSlot(2)) && ingredients.containsKey(menu.getSlot(3));
    }
}
