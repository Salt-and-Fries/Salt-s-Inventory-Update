package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeIngredientOptions;
import com.salts_inventory_update.compat.CompatibilityLog;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.Nullable;

/** JEI's controller requires an open RecipesGui. Use the same renderer, grid and key binding
 * without opening that screen or registering a global pin in another GUI's input manager. */
final class JeiIngredientOptions<G> {
    private final IGuiHelper helper;
    private final Function<G, Object> unwrap;
    private final Function<ITypedIngredient<?>, RecipeBrowserEntry> wrap;
    private final Object key;
    private final Constructor<?> grid, renderer, tooltip;
    private final Method down, displayed, replace, draw, contains, move, ingredient, scroll, start, drag, stop;

    static <G> @Nullable JeiIngredientOptions<G> connect(IJeiRuntime runtime, Class<?> graphics,
            Function<G, Object> unwrap, Function<ITypedIngredient<?>, RecipeBrowserEntry> wrap) {
        if (!runtime.getRecipesGui().getClass().getName().equals("mezz.jei.gui.recipes.RecipesGui")) return null;
        try {
            return new JeiIngredientOptions<>(runtime, graphics, unwrap, wrap);
        } catch (ReflectiveOperationException failure) {
            // Older JEI builds predate pinnable slot hints.
            CompatibilityLog.warn("JEI ingredient pinning unavailable on this browser version: {}", failure.toString());
            return null;
        }
    }

    private JeiIngredientOptions(IJeiRuntime runtime, Class<?> graphics, Function<G, Object> unwrap,
            Function<ITypedIngredient<?>, RecipeBrowserEntry> wrap) throws ReflectiveOperationException {
        this.helper = runtime.getJeiHelpers().getGuiHelper();
        this.unwrap = unwrap;
        this.wrap = wrap;
        key = Class.forName("mezz.jei.common.input.IInternalKeyMappings")
                .getMethod("getPauseRecipeCycling").invoke(runtime.getKeyMappings());
        down = Class.forName("mezz.jei.common.input.keys.IJeiKeyMappingInternal").getMethod("isDown");
        // The compile-time JEI APIs for several releases predate this pin-specific method.
        displayed = IRecipeSlotView.class.getMethod("getDisplayedIngredients");
        var recipes = "mezz.jei.gui.recipes.";
        var options = Class.forName(recipes + "InteractiveIngredientGridTooltipComponent");
        var background = Class.forName(recipes + "PinnedTooltipRenderer");
        var lines = Class.forName("mezz.jei.common.gui.JeiTooltip");
        grid = options.getConstructor(IGuiHelper.class, List.class);
        renderer = background.getConstructor(int.class, int.class);
        tooltip = lines.getConstructor();
        replace = Class.forName(recipes + "InteractiveIngredientTooltip")
                .getDeclaredMethod("replaceIngredientGrid", ITooltipBuilder.class, TooltipComponent.class);
        replace.setAccessible(true);
        draw = background.getMethod("draw", graphics, lines);
        contains = background.getMethod("isMouseOver", double.class, double.class);
        move = options.getMethod("setMousePosition", double.class, double.class);
        ingredient = options.getMethod("getTypedIngredientUnderMouse", double.class, double.class);
        scroll = options.getMethod("mouseScrolled", double.class);
        start = options.getMethod("startScrollbarDrag", double.class, double.class);
        drag = options.getMethod("mouseDragged", double.class);
        stop = options.getMethod("stopScrollbarDrag");
    }

    @Nullable RecipeIngredientOptions<G> open(IRecipeLayoutDrawable<?> layout, int x, int y) {
        if (!(boolean) call(down, key)) return null;
        var under = layout.getSlotUnderMouse(x, y);
        if (under.isEmpty()) return null;
        var slot = under.get().slot();
        var choices = ((java.util.stream.Stream<?>) call(displayed, slot)).toList();
        if (choices.size() < 2) return null;
        try {
            var options = grid.newInstance(helper, choices);
            var panel = renderer.newInstance(x, y);
            return new RecipeIngredientOptions<>() {
                public boolean held() { return (boolean) call(down, key); }
                public boolean contains(double x, double y) { return (boolean) call(contains, panel, x, y); }
                public boolean startDrag(double x, double y) { return (boolean) call(start, options, x, y); }
                public void drag(double y) { call(drag, options, y); }
                public void stopDrag() { call(stop, options); }
                public void scroll(double delta) { call(scroll, options, delta); }

                public @Nullable RecipeBrowserEntry ingredient(double x, double y) {
                    var entry = (Optional<?>) call(ingredient, options, x, y);
                    return entry.isPresent() ? wrap.apply((ITypedIngredient<?>) entry.get()) : null;
                }

                public void draw(G graphics, int mouseX, int mouseY) {
                    ITooltipBuilder lines;
                    try {
                        lines = (ITooltipBuilder) tooltip.newInstance();
                    } catch (ReflectiveOperationException error) {
                        throw new IllegalStateException("Cannot create JEI tooltip", error);
                    }
                    slot.getTooltip(lines);
                    call(replace, null, lines, options);
                    call(move, options, (double) mouseX, (double) mouseY);
                    call(draw, panel, unwrap.apply(graphics), lines);
                }
            };
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot create JEI ingredient grid", error);
        }
    }

    private static Object call(Method method, @Nullable Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("JEI ingredient grid failed at " + method.getName(), error);
        }
    }
}
