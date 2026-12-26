package org.siu.reference;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/** Use JEI's own output focus and press the first visible recipe's real transfer control. */
final class NativeJei {
    static final String SCREEN = "mezz.jei.gui.recipes.RecipesGui";

    private NativeJei() {}

    static void show(ItemStack result) {
        try {
            Object runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            var api = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
            var helpers = api.getMethod("getJeiHelpers").invoke(runtime);
            var factory = Class.forName("mezz.jei.api.helpers.IJeiHelpers").getMethod("getFocusFactory").invoke(helpers);
            var role = Class.forName("mezz.jei.api.recipe.RecipeIngredientRole");
            var ingredient = Class.forName("mezz.jei.api.ingredients.IIngredientType");
            var item = Class.forName("mezz.jei.api.constants.VanillaTypes").getField("ITEM_STACK").get(null);
            var focus = Class.forName("mezz.jei.api.recipe.IFocusFactory")
                    .getMethod("createFocus", role, ingredient, Object.class)
                    .invoke(factory, role.getField("OUTPUT").get(null), item, result);
            Class.forName("mezz.jei.api.runtime.IRecipesGui").getMethod("show", List.class)
                    .invoke(api.getMethod("getRecipesGui").invoke(runtime), List.of(focus));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open a JEI recipe", failure);
        }
    }

    static boolean open(Screen screen) {
        return screen != null && screen.getClass().getName().equals(SCREEN);
    }

    static void hover(Minecraft mc) {
        var screen = Client.screen(mc);
        try {
            var entries = (List<?>) field(field(screen, "layouts"), "recipeLayoutsWithButtons");
            var recipe = field(entries.get(0), "recipeLayout");
            var layout = Class.forName("mezz.jei.api.gui.IRecipeLayoutDrawable");
            Object base = layout.getMethod("getRect").invoke(recipe);
            Object button = layout.getMethod("getRecipeTransferButtonArea").invoke(recipe);
            int x = coordinate(base, "X") + coordinate(button, "X") + coordinate(button, "Width") / 2;
            int y = coordinate(base, "Y") + coordinate(button, "Y") + coordinate(button, "Height") / 2;
            NativeReference.pointer(mc, screen, x, y);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate JEI recipe transfer", failure);
        }
    }

    static void click(Minecraft mc) {
        if (!open(Client.screen(mc))) throw new IllegalStateException("No JEI recipe visible");
        try {
            Object handle;
            try {
                handle = mc.getWindow().getClass().getMethod("getWindow").invoke(mc.getWindow());
            } catch (NoSuchMethodException modern) {
                // The 1.21.11 and 26.1.2 EP reference clients use the newer GLFW callback.
                handle = mc.getWindow().getClass().getMethod("handle").invoke(mc.getWindow());
                var type = Class.forName("net.minecraft.client.input.MouseButtonInfo");
                var left = type.getConstructor(int.class, int.class).newInstance(0, 0);
                var press = mc.mouseHandler.getClass().getDeclaredMethod("onButton", long.class, type, int.class);
                press.setAccessible(true);
                try {
                    press.invoke(mc.mouseHandler, handle, left, 1);
                } finally {
                    press.invoke(mc.mouseHandler, handle, left, 0);
                }
                return;
            }
            // JEI 19 consumes the NeoForge input callback ahead of Screen.mouseClicked.
            var press = mc.mouseHandler.getClass().getDeclaredMethod("onPress", long.class, int.class, int.class, int.class);
            press.setAccessible(true);
            try {
                press.invoke(mc.mouseHandler, handle, 0, 1, 0);
            } finally {
                press.invoke(mc.mouseHandler, handle, 0, 0, 0);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click JEI recipe transfer", failure);
        }
    }

    private static Object field(Object object, String name) throws ReflectiveOperationException {
        var member = object.getClass().getDeclaredField(name);
        member.setAccessible(true);
        return member.get(object);
    }

    private static int coordinate(Object rect, String name) throws ReflectiveOperationException {
        return (int) rect.getClass().getMethod("get" + name).invoke(rect);
    }
}
