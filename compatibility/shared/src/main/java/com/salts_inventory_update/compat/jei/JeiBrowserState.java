package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSortStage;
import com.salts_inventory_update.compat.CompatibilityLog;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.transfer.IRecipeTransferManager;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import org.jspecify.annotations.Nullable;

/**
 * JEI exposes neither its bookmark store nor its sorting preferences through the public API.
 * Bind the installed GUI once per runtime. Never retain a previous world's registry access.
 */
final class JeiBrowserState {
    private final IIngredientManager ingredients;
    private final Object bookmarks, history;
    private final @Nullable Object factory;
    private final Function<Object, Object> makeRecipe;
    private final Predicate<Object> enabled;
    private final Consumer<Object> toggleStage;
    private final Method makeIngredient, contains, toggle, addHistory;
    private final Method favorites, recent, typedIngredient, bookmark;
    private final Map<RecipeBrowserSortStage, Object> stages = new EnumMap<>(RecipeBrowserSortStage.class);
    // A bookmark contains the recipe, not its GUI layout. Dropping a layout frees this entry.
    private final Map<Object, Optional<Object>> byLayout = new WeakHashMap<>();

    static @Nullable JeiBrowserState connect(IJeiRuntime runtime, boolean legacyIngredients) {
        Object overlay = runtime.getBookmarkOverlay();
        // JEI can run headless behind a different recipe browser.
        if (!overlay.getClass().getName().equals("mezz.jei.gui.overlay.bookmarks.BookmarkOverlay")) return null;
        try {
            return new JeiBrowserState(runtime, overlay, legacyIngredients);
        } catch (ReflectiveOperationException failure) {
            CompatibilityLog.warn("JEI bookmark and sort contracts are unavailable: {}", failure.toString());
            return null;
        }
    }

    private JeiBrowserState(IJeiRuntime runtime, Object overlay, boolean legacyIngredients)
            throws ReflectiveOperationException {
        ingredients = runtime.getIngredientManager();
        // JEI 15.20 already has recipe bookmarks and sorting. The list accessor
        // and transfer-service overload were added later in the 1.20.1 line.
        var recipe = Class.forName("mezz.jei.gui.bookmarks.RecipeBookmark");
        var settings = Class.forName("mezz.jei.common.config.IClientConfig");
        var stage = Class.forName("mezz.jei.common.config.RecipeSorterStage");
        if (legacyIngredients && java.util.Arrays.stream(overlay.getClass().getMethods())
                .noneMatch(method -> method.getName().equals("getBookmarkList"))) {
            bookmarks = field(overlay, "bookmarkList");
            var create = recipe.getMethod("create", IRecipeLayoutDrawable.class, IIngredientManager.class);
            makeRecipe = layout -> invoke(create, null, layout, ingredients);
            var config = field(overlay, "clientConfig");
            var selected = settings.getMethod("getRecipeSorterStages");
            var enable = settings.getMethod("enableRecipeSorterStage", stage);
            var disable = settings.getMethod("disableRecipeSorterStage", stage);
            enabled = key -> ((java.util.Set<?>) invoke(selected, config)).contains(key);
            toggleStage = key -> invoke(enabled.test(key) ? disable : enable, config, key);
        } else {
            bookmarks = overlay.getClass().getMethod("getBookmarkList").invoke(overlay);
            var service = Class.forName("mezz.jei.common.transfer.RecipeTransferService");
            var transfer = service.getConstructor(IRecipeTransferManager.class).newInstance(runtime.getRecipeTransferManager());
            var create = recipe.getMethod("create", IRecipeLayoutDrawable.class, IIngredientManager.class, service);
            makeRecipe = layout -> invoke(create, null, layout, ingredients, transfer);
            var configs = Class.forName("mezz.jei.common.Internal").getMethod("getClientConfigs").invoke(null);
            var config = Class.forName("mezz.jei.common.config.IClientConfigs").getMethod("getClientConfig").invoke(configs);
            var read = stage.getMethod("isEnabled", settings);
            var write = stage.getMethod("setEnabled", settings, boolean.class);
            enabled = key -> (boolean) invoke(read, key, config);
            toggleStage = key -> invoke(write, key, config, !enabled.test(key));
        }
        Object historyOverlay = field(overlay, "lookupHistoryOverlay");
        history = historyOverlay.getClass().getMethod("getLookupHistory").invoke(historyOverlay);
        Class<?> mark = Class.forName("mezz.jei.gui.bookmarks.IBookmark");
        if (legacyIngredients) {
            factory = null;
            makeIngredient = Class.forName("mezz.jei.gui.bookmarks.IngredientBookmark")
                    .getMethod("create", ITypedIngredient.class, IIngredientManager.class);
        } else {
            factory = field(bookmarks, "bookmarkFactory");
            makeIngredient = factory.getClass().getMethod("create", ITypedIngredient.class);
        }
        contains = bookmarks.getClass().getMethod("contains", mark);
        toggle = bookmarks.getClass().getMethod("toggleBookmark", mark);
        addHistory = history.getClass().getMethod("add", mark);
        favorites = bookmarks.getClass().getMethod("getElements");
        recent = history.getClass().getMethod("getElements");
        Class<?> element = Class.forName("mezz.jei.gui.overlay.elements.IElement");
        typedIngredient = element.getMethod("getTypedIngredient");
        bookmark = element.getMethod("getBookmark");

        for (var key : RecipeBrowserSortStage.values()) {
            stages.put(key, stage.getField(key.name()).get(null));
        }
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static Object invoke(Method method, @Nullable Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("JEI failed during " + method, failure);
        }
    }

    private @Nullable Object recipeBookmark(RecipeBrowserRecipe recipe) {
        return byLayout.computeIfAbsent(recipe.layout(), layout ->
                Optional.ofNullable(makeRecipe.apply(layout))).orElse(null);
    }

    boolean canBookmark(RecipeBrowserRecipe recipe) {
        return recipeBookmark(recipe) != null;
    }

    boolean bookmarked(RecipeBrowserRecipe recipe) {
        var saved = recipeBookmark(recipe);
        return saved != null && (boolean) invoke(contains, bookmarks, saved);
    }

    void toggleBookmark(RecipeBrowserRecipe recipe) {
        var saved = recipeBookmark(recipe);
        if (saved != null) invoke(toggle, bookmarks, saved);
    }

    boolean enabled(RecipeBrowserSortStage stage) {
        return enabled.test(stages.get(stage));
    }

    void toggleSort(RecipeBrowserSortStage stage) {
        toggleStage.accept(stages.get(stage));
    }

    void addHistory(ITypedIngredient<?> ingredient) {
        var saved = factory == null ? invoke(makeIngredient, null, ingredient, ingredients)
                : invoke(makeIngredient, factory, ingredient);
        if (saved != null) invoke(addHistory, history, saved);
    }

    List<RecipeBrowserEntry> favorites() { return entries(favorites, bookmarks); }
    List<RecipeBrowserEntry> recent() { return entries(recent, history); }

    private List<RecipeBrowserEntry> entries(Method getter, Object source) {
        var elements = (List<?>) invoke(getter, source);
        var entries = new ArrayList<RecipeBrowserEntry>(elements.size());
        for (Object element : elements) {
            var value = (ITypedIngredient<?>) invoke(typedIngredient, element);
            Object saved = ((Optional<?>) invoke(bookmark, element)).orElse(null);
            entries.add(new RecipeBrowserEntry(value.getType().getUid(), value.getType(), value.getIngredient(), saved));
        }
        return entries;
    }
}
