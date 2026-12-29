package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Observe the real JEI screen and drive recipe lookup controls. */
public final class JeiLookup {
    public static final String VIEWER = "mezz.jei.gui.recipes.RecipesGui";

    private JeiLookup() {}

    private static Object logic(Object screen) throws ReflectiveOperationException {
        var field = screen.getClass().getDeclaredField("logic");
        field.setAccessible(true);
        return field.get(screen);
    }

    /** Read the focused ingredient and its direction without asking JEI to change tabs. */
    public static boolean focused(Object screen, net.minecraft.world.item.Item item, boolean uses) {
        if (screen == null || !VIEWER.equals(screen.getClass().getName())) return false;
        try {
            var owner = logic(screen);
            var field = owner.getClass().getDeclaredField("state");
            field.setAccessible(true);
            Object group = Class.forName("mezz.jei.gui.recipes.lookups.ILookupState")
                    .getMethod("getFocuses").invoke(field.get(owner));
            var entries = (List<?>) Class.forName("mezz.jei.api.recipe.IFocusGroup").getMethod("getAllFocuses").invoke(group);
            var focus = Class.forName("mezz.jei.api.recipe.IFocus");
            var stack = Class.forName("mezz.jei.api.ingredients.ITypedIngredient").getMethod("getItemStack");
            for (var entry : entries) {
                var role = (Enum<?>) focus.getMethod("getRole").invoke(entry);
                if (!role.name().equals(uses ? "INPUT" : "OUTPUT")) continue;
                var ingredient = focus.getMethod("getTypedValue").invoke(entry);
                var value = (java.util.Optional<?>) stack.invoke(ingredient);
                if (value.orElse(null) instanceof net.minecraft.world.item.ItemStack sample && sample.is(item)) return true;
            }
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect JEI's focused item", failure);
        }
    }

    /** Read the selected tab without driving a selection or altering the current focus. */
    public static boolean selected(Object screen, String categoryClass) {
        if (screen == null || !VIEWER.equals(screen.getClass().getName())) return false;
        try {
            Object category = Class.forName("mezz.jei.gui.recipes.IRecipeGuiLogic")
                    .getMethod("getSelectedRecipeCategory").invoke(logic(screen));
            return category != null && categoryClass.equals(category.getClass().getName());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the active JEI category", failure);
        }
    }

    /** Send the ordinary recipe key through the game's keyboard handler so vanilla JEI receives its real input event. */
    public static void lookup(Minecraft mc) {
        lookup(mc, false);
    }

    public static void lookup(Minecraft mc, boolean uses) {
        try {
            var keyboard = Minecraft.class.getField("keyboardHandler").get(mc);
            var method = keyboard.getClass().getDeclaredMethod("keyPress", long.class, int.class, int.class, int.class, int.class);
            method.setAccessible(true);
            var window = mc.getWindow().getClass().getMethod("getWindow").invoke(mc.getWindow());
            int key = uses ? InputConstants.KEY_U : InputConstants.KEY_R;
            method.invoke(keyboard, window, key, 0, 1, 0);
            method.invoke(keyboard, window, key, 0, 0, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot send recipe key", failure);
        }
    }

    public static void lookup(Minecraft mc, String version) {
        if (CreativeInput.classic(version)) {
            lookup(mc);
            return;
        }
        try {
            var keyboard = Minecraft.class.getField("keyboardHandler").get(mc);
            var type = Class.forName("net.minecraft.client.input.KeyEvent");
            var send = keyboard.getClass().getDeclaredMethod("keyPress", long.class, int.class, type);
            send.setAccessible(true);
            var window = mc.getWindow().getClass().getMethod("handle").invoke(mc.getWindow());
            var event = type.getConstructor(int.class, int.class, int.class).newInstance(InputConstants.KEY_R, 0, 0);
            send.invoke(keyboard, window, 1, event);
            send.invoke(keyboard, window, 0, event);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot send recipe key on " + version, failure);
        }
    }

    /** Use JEI's published category instance, preserving JEI's item focus. */
    public static void select(Screen screen, String owner, String fieldName) {
        try {
            select(screen, Class.forName(owner).getField(fieldName).get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve " + owner + "." + fieldName, failure);
        }
    }

    public static void selectCategory(Screen screen, String className) {
        select(screen, className);
    }

    private static void select(Screen screen, Object target) {
        try {
            var logic = logic(screen);
            var api = Class.forName("mezz.jei.gui.recipes.IRecipeGuiLogic");
            var category = Class.forName("mezz.jei.api.recipe.category.IRecipeCategory");
            for (var current : (List<?>) api.getMethod("getRecipeCategories").invoke(logic)) {
                if (target.equals(current.getClass().getName())
                        || target.equals(category.getMethod("getRecipeType").invoke(current))) {
                    api.getMethod("setRecipeCategory", category).invoke(logic, current);
                    if (api.getMethod("getSelectedRecipeCategory").invoke(logic) == current) return;
                }
            }
            throw new IllegalStateException("Missing JEI tab " + target);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot select " + target, failure);
        }
    }
}
