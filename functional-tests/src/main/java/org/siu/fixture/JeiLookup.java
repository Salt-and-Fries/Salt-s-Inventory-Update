package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Focused lookup through JEI 15 and 19 on Forge 1.20.1 and NeoForge 1.21.1. */
public final class JeiLookup {
    public static final String VIEWER = "mezz.jei.gui.recipes.RecipesGui";

    private JeiLookup() {}

    /** Send the ordinary recipe key through the game's keyboard handler so vanilla JEI receives its real input event. */
    public static void lookup(Minecraft mc) {
        try {
            var keyboard = Minecraft.class.getField("keyboardHandler").get(mc);
            var method = keyboard.getClass().getDeclaredMethod("keyPress", long.class, int.class, int.class, int.class, int.class);
            method.setAccessible(true);
            var window = mc.getWindow().getClass().getMethod("getWindow").invoke(mc.getWindow());
            method.invoke(keyboard, window, InputConstants.KEY_R, 0, 1, 0);
            method.invoke(keyboard, window, InputConstants.KEY_R, 0, 0, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot send recipe key", failure);
        }
    }

    /** Use JEI's published category instance, preserving JEI's item focus. */
    public static void select(Screen screen, String owner, String fieldName) {
        try {
            var field = screen.getClass().getDeclaredField("logic");
            field.setAccessible(true);
            var logic = field.get(screen);
            var api = Class.forName("mezz.jei.gui.recipes.IRecipeGuiLogic");
            var category = Class.forName("mezz.jei.api.recipe.category.IRecipeCategory");
            var target = Class.forName(owner).getField(fieldName).get(null);
            for (var current : (List<?>) api.getMethod("getRecipeCategories").invoke(logic)) {
                if (target.equals(category.getMethod("getRecipeType").invoke(current))) {
                    api.getMethod("setRecipeCategory", category).invoke(logic, current);
                    if (api.getMethod("getSelectedRecipeCategory").invoke(logic) == current) return;
                }
            }
            throw new IllegalStateException("Missing JEI tab " + owner + "." + fieldName);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot select " + owner + "." + fieldName, failure);
        }
    }
}
