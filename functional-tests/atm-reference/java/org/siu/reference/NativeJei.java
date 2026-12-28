package org.siu.reference;

import java.util.List;
import org.siu.fixture.ObserverNames;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/** Use JEI's own output focus and press the first visible recipe's real transfer control. */
final class NativeJei {
    static final String SCREEN = "mezz.jei.gui.recipes.RecipesGui";

    private NativeJei() {}

    /** Call the publisher's live JEI target at a native well, without synthesizing an item click. */
    static void sample(Screen screen, ItemStack sample, int x, int y) {
        try {
            var runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            var api = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
            var getManager = api.getMethod("getIngredientManager");
            var create = getManager.getReturnType().getMethod("createTypedIngredient", Object.class);
            var ingredient = ((java.util.Optional<?>) create.invoke(getManager.invoke(runtime), sample)).orElseThrow();
            var helper = api.getMethod("getScreenHelper");
            var handlers = (List<?>) helper.getReturnType().getMethod("getGhostIngredientHandlers", Screen.class)
                    .invoke(helper.invoke(runtime), screen);
            var handler = Class.forName("mezz.jei.api.gui.handlers.IGhostIngredientHandler");
            var target = Class.forName(handler.getName() + "$Target");
            var query = handler.getMethod("getTargetsTyped", Screen.class,
                    Class.forName("mezz.jei.api.ingredients.ITypedIngredient"), boolean.class);
            for (var owner : handlers) {
                try {
                    for (var cell : (List<?>) query.invoke(owner, screen, ingredient, true)) {
                        var area = (net.minecraft.client.renderer.Rect2i) target.getMethod("getArea").invoke(cell);
                        if (x < area.getX() || y < area.getY() || x >= area.getX() + area.getWidth()
                                || y >= area.getY() + area.getHeight()) continue;
                        target.getMethod("accept", Object.class).invoke(cell, sample.copy());
                        return;
                    }
                } finally {
                    handler.getMethod("onComplete").invoke(owner);
                }
            }
            throw new IllegalStateException("No native JEI sample at " + x + "," + y);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use native JEI sample target", failure);
        }
    }

    static void filter(String text) {
        try {
            Object runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            var api = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
            Object filter = api.getMethod("getIngredientFilter").invoke(runtime);
            Class.forName("mezz.jei.api.runtime.IIngredientFilter").getMethod("setFilterText", String.class)
                    .invoke(filter, text);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot set native JEI filter", failure);
        }
    }

    static boolean visible(String itemId) {
        try {
            Object runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            var api = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
            var overlay = api.getMethod("getIngredientListOverlay").invoke(runtime);
            var list = Class.forName("mezz.jei.api.runtime.IIngredientListOverlay");
            if (!(boolean) list.getMethod("isListDisplayed").invoke(overlay)) return false;
            var type = Class.forName("mezz.jei.api.ingredients.IIngredientType");
            var items = Class.forName("mezz.jei.api.constants.VanillaTypes").getField("ITEM_STACK").get(null);
            var visible = (List<?>) list.getMethod("getVisibleIngredients", type).invoke(overlay, items);
            return visible.stream().anyMatch(value -> value instanceof ItemStack stack && stack.is(Client.item(itemId)));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot query native JEI catalogue", failure);
        }
    }

    static boolean experience(Minecraft mc, boolean hover, boolean pointed) {
        try {
            var runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            var api = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
            var overlay = api.getMethod("getIngredientListOverlay").invoke(runtime);
            var list = Class.forName("mezz.jei.api.runtime.IIngredientListOverlay");
            if (!(boolean) list.getMethod("isListDisplayed").invoke(overlay)) return false;
            var type = Class.forName("mezz.jei.api.ingredients.IIngredientType");
            var xp = Class.forName("es.degrassi.experiencelib.api.xei.jei.IngredientTypes").getField("EXPERIENCE").get(null);
            if (pointed) return org.siu.fixture.XpCatalog.experience(
                    list.getMethod("getIngredientUnderMouse", type).invoke(overlay, xp));
            var visible = (List<?>) list.getMethod("getVisibleIngredients", type).invoke(overlay, xp);
            if (visible.size() != 1 || !org.siu.fixture.XpCatalog.experience(visible.get(0))) return false;
            if (hover) {
                var contents = field(overlay, "contents");
                var grid = contents.getClass().getMethod("getIngredientGridArea").invoke(contents);
                NativeReference.pointer(mc, Client.screen(mc), coordinate(grid, "X") + 9, coordinate(grid, "Y") + 9);
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect native JEI experience", failure);
        }
    }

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

    static void hoverRecipe(Minecraft mc, org.siu.fixture.FtbRecipe page) {
        var screen = Client.screen(mc);
        try {
            var entries = (List<?>) field(field(screen, "layouts"), "recipeLayoutsWithButtons");
            var recipe = field(entries.get(0), "recipeLayout");
            var layout = Class.forName("mezz.jei.api.gui.IRecipeLayoutDrawable");
            var displayed = layout.getMethod("getRecipeCategory").invoke(recipe);
            if (!page.owner.equals(displayed.getClass().getName()))
                throw new IllegalStateException("Expected JEI category " + page.owner + " but got " + displayed);
            Object base = layout.getMethod("getRect").invoke(recipe);
            NativeReference.pointer(mc, screen, coordinate(base, "X") + page.x(coordinate(base, "Width")),
                    coordinate(base, "Y") + page.y());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate JEI recipe " + page.category, failure);
        }
    }

    static Object firstLayout(Minecraft mc) {
        try {
            var rows = (List<?>) field(field(Client.screen(mc), "layouts"), "recipeLayoutsWithButtons");
            return field(rows.get(0), "recipeLayout");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate the first JEI layout", failure);
        }
    }

    static void hoverShare(Minecraft mc) {
        var screen = Client.screen(mc);
        try {
            var rows = (List<?>) field(field(screen, "layouts"), "recipeLayoutsWithButtons");
            var buttons = (List<?>) field(rows.get(0), "buttons");
            for (Object button : buttons) {
                if (!field(button, "controller").getClass().getSimpleName().equals("RecipeShareButtonController")) continue;
                var area = button.getClass().getMethod("getArea").invoke(button);
                NativeReference.pointer(mc, screen, coordinate(area, "X") + coordinate(area, "Width") / 2,
                        coordinate(area, "Y") + coordinate(area, "Height") / 2);
                return;
            }
            throw new IllegalStateException("Sharing plugin provided no crafting button");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate JEI share button", failure);
        }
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
        leftClick(mc);
    }

    /** Drive Minecraft's input callback so loader and JEI pre-screen listeners see it. */
    static void leftClick(Minecraft mc) {
        int button = com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
        try {
            Object handle;
            try {
                handle = ObserverNames.method(mc.getWindow().getClass(), "getWindow").invoke(mc.getWindow());
            } catch (NoSuchMethodException modern) {
                // 26.3 uses SDL button numbers, earlier releases use GLFW.
                handle = mc.getWindow().getClass().getMethod("handle").invoke(mc.getWindow());
                var type = Class.forName("net.minecraft.client.input.MouseButtonInfo");
                var left = type.getConstructor(int.class, int.class).newInstance(button, 0);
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
            var press = ObserverNames.declaredMethod(mc.mouseHandler.getClass(), "onPress", long.class, int.class, int.class, int.class);
            press.setAccessible(true);
            try {
                press.invoke(mc.mouseHandler, handle, button, 1, 0);
            } finally {
                press.invoke(mc.mouseHandler, handle, button, 0, 0);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click JEI control", failure);
        }
    }

    private static Object field(Object object, String name) throws ReflectiveOperationException {
        var member = object.getClass().getDeclaredField(name);
        member.setAccessible(true);
        return member.get(object);
    }

    private static int coordinate(Object rect, String name) throws ReflectiveOperationException {
        return (int) ObserverNames.method(rect.getClass(), "get" + name).invoke(rect);
    }
}
