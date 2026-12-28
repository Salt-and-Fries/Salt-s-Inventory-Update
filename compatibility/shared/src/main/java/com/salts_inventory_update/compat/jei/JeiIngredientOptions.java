package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeIngredientOptions;
import com.salts_inventory_update.compat.CompatibilityLog;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.Nullable;

/** JEI's controller requires an open RecipesGui. Use the same renderer, grid and key binding
 * without opening that screen or registering a global pin in another GUI's input manager. */
final class JeiIngredientOptions<G> {
    private final IGuiHelper helper;
    private final IIngredientManager manager;
    private final Consumer<G> nextLayer;
    private final Function<G, Object> unwrap;
    private final Function<ITypedIngredient<?>, RecipeBrowserEntry> wrap;
    private final Object key;
    private final Constructor<?> grid, renderer, tooltip;
    private final Method down, displayed, replace, draw, contains, move, ingredient, scroll, start, drag, stop;

    private final Method getArea, left, top, width, height, richTooltip, drawChoice;

    static <G> @Nullable JeiIngredientOptions<G> connect(IJeiRuntime runtime, Class<?> graphics,
            Function<G, Object> unwrap, Consumer<G> nextLayer, Function<ITypedIngredient<?>, RecipeBrowserEntry> wrap) {
        if (!runtime.getRecipesGui().getClass().getName().equals("mezz.jei.gui.recipes.RecipesGui")) return null;
        try {
            // JEI 15.20 has no cycling shortcut or pin UI. Preserve normal ingredient tooltips.
            var keys = Class.forName("mezz.jei.common.input.IInternalKeyMappings");
            if (java.util.Arrays.stream(keys.getMethods()).noneMatch(key -> key.getName().equals("getPauseRecipeCycling")))
                return null;
            return new JeiIngredientOptions<>(runtime, graphics, unwrap, nextLayer, wrap);
        } catch (ReflectiveOperationException failure) {
            CompatibilityLog.warn("JEI ingredient pinning unavailable on this browser version: {}", failure.toString());
            return null;
        }
    }

    private JeiIngredientOptions(IJeiRuntime runtime, Class<?> graphics, Function<G, Object> unwrap,
            Consumer<G> nextLayer, Function<ITypedIngredient<?>, RecipeBrowserEntry> wrap) throws ReflectiveOperationException {
        this.helper = runtime.getJeiHelpers().getGuiHelper();
        this.manager = runtime.getIngredientManager();
        this.nextLayer = nextLayer;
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
        getArea = background.getDeclaredMethod("getArea");
        getArea.setAccessible(true);
        var rect = getArea.getReturnType();
        left = rect.getMethod("getX");
        top = rect.getMethod("getY");
        width = rect.getMethod("getWidth");
        height = rect.getMethod("getHeight");
        richTooltip = Class.forName("mezz.jei.common.util.SafeIngredientUtil").getMethod("getRichTooltip",
                ITooltipBuilder.class, IIngredientManager.class, IIngredientRenderer.class, ITypedIngredient.class);
        drawChoice = lines.getDeclaredMethod("draw", graphics, int.class, int.class, ITypedIngredient.class,
                IIngredientRenderer.class, IIngredientManager.class, ClientTooltipPositioner.class);
        drawChoice.setAccessible(true);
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
                    ITooltipBuilder lines = newTooltip();
                    slot.getTooltip(lines);
                    call(replace, null, lines, options);
                    call(move, options, (double) mouseX, (double) mouseY);
                    call(draw, panel, unwrap.apply(graphics), lines);
                    var entry = (Optional<?>) call(ingredient, options, (double) mouseX, (double) mouseY);
                    if (entry.isPresent()) {
                        var rect = call(getArea, panel);
                        var position = new PinnedChoicePosition((int) call(left, rect), (int) call(top, rect),
                                (int) call(width, rect), (int) call(height, rect));
                        drawIngredient(graphics, mouseX, mouseY, (ITypedIngredient<?>) entry.get(), position);
                    }
                }
            };
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot create JEI ingredient grid", error);
        }
    }

    private ITooltipBuilder newTooltip() {
        try {
            return (ITooltipBuilder) tooltip.newInstance();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot create JEI tooltip", error);
        }
    }

    private <T> void drawIngredient(G graphics, int x, int y, ITypedIngredient<T> entry, ClientTooltipPositioner position) {
        var lines = newTooltip();
        var typeRenderer = manager.getIngredientRenderer(entry.getType());
        call(richTooltip, null, lines, manager, typeRenderer, entry);
        nextLayer.accept(graphics);
        call(drawChoice, lines, unwrap.apply(graphics), x, y, entry, typeRenderer, manager, position);
    }

    private static Object call(Method method, @Nullable Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("JEI ingredient grid failed at " + method.getName(), error);
        }
    }
}
