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
    private final Object bookmarks, history, transfer, config;
    private final @Nullable Object factory;
    private final Method makeRecipe, makeIngredient, contains, toggle, addHistory;
    private final Method favorites, recent, typedIngredient, bookmark, enabled, setEnabled;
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
        bookmarks = overlay.getClass().getMethod("getBookmarkList").invoke(overlay);
        Object historyOverlay = field(overlay, "lookupHistoryOverlay");
        history = historyOverlay.getClass().getMethod("getLookupHistory").invoke(historyOverlay);
        Class<?> mark = Class.forName("mezz.jei.gui.bookmarks.IBookmark");
        Class<?> service = Class.forName("mezz.jei.common.transfer.RecipeTransferService");
        transfer = service.getConstructor(IRecipeTransferManager.class).newInstance(runtime.getRecipeTransferManager());
        makeRecipe = Class.forName("mezz.jei.gui.bookmarks.RecipeBookmark")
                .getMethod("create", IRecipeLayoutDrawable.class, IIngredientManager.class, service);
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

        Object configs = Class.forName("mezz.jei.common.Internal").getMethod("getClientConfigs").invoke(null);
        config = Class.forName("mezz.jei.common.config.IClientConfigs").getMethod("getClientConfig").invoke(configs);
        Class<?> settings = Class.forName("mezz.jei.common.config.IClientConfig");
        Class<?> stage = Class.forName("mezz.jei.common.config.RecipeSorterStage");
        enabled = stage.getMethod("isEnabled", settings);
        setEnabled = stage.getMethod("setEnabled", settings, boolean.class);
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
                Optional.ofNullable(invoke(makeRecipe, null, layout, ingredients, transfer))).orElse(null);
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
        return (boolean) invoke(enabled, stages.get(stage), config);
    }

    void toggleSort(RecipeBrowserSortStage stage) {
        invoke(setEnabled, stages.get(stage), config, !enabled(stage));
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
