package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferRect;
import java.lang.reflect.Field;
import java.util.List;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** Let each approved provider plan against its real inventory and persistent crafting grid. */
public final class NativeCraftingJei {
    private NativeCraftingJei() {}

    private static final String UNIVERSAL = "mezz.jei.library.recipes.UniversalRecipeTransferHandlerAdapter";
    private static final ClassValue<Field> UNIVERSAL_HANDLER = new ClassValue<>() {
        @Override protected Field computeValue(Class<?> adapter) {
            try {
                Field field = adapter.getDeclaredField("universalRecipeTransferHandler");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException failure) {
                throw new IllegalStateException("Cannot identify the JEI universal transfer provider", failure);
            }
        }
    };

    public static String nativeHandlerName(IRecipeTransferHandler<?, ?> handler) {
        // JEI wraps universal recipes, including pattern grids. Inspect its owner, then preview and
        // activate through the same adapter that JEI returned for this menu.
        if (!handler.getClass().getName().equals(UNIVERSAL)) return handler.getClass().getName();
        try {
            return UNIVERSAL_HANDLER.get(handler.getClass()).get(handler).getClass().getName();
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read the JEI universal transfer provider", failure);
        }
    }

    public static boolean supports(AbstractContainerMenu menu) {
        return menu instanceof NativeCraftingMenu target && target.siu$hasRecipeTarget();
    }

    // Universal handlers and RFTools grids accept at most nine item inputs
    // and a single real output. A render-only result cannot be transferred.
    private static @Nullable IRecipeSlotsView itemPattern(IRecipeSlotsView slots, boolean outputFirst) {
        var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT);
        var outputs = slots.getSlotViews(RecipeIngredientRole.OUTPUT);
        if (inputs.size() > 9 || outputs.size() != 1 || outputs.get(0).getDisplayedItemStack().isEmpty()) return null;
        boolean any = false;
        for (var input : inputs) {
            if (input.isEmpty()) continue;
            if (input.getDisplayedItemStack().isEmpty()) return null;
            any = true;
        }
        if (!any) return null;
        if (!outputFirst) return slots;
        var all = slots.getSlotViews();
        var ordered = McJtyGrid.transferOrder(all, inputs, outputs.get(0));
        return ordered == all ? slots : () -> ordered;
    }

    public static @Nullable RecipeBrowserTransferPlan plan(AbstractContainerMenu menu, IRecipeLayoutDrawable<?> layout,
            IRecipeTransferHandler<AbstractContainerMenu, Object> handler) {
        if (!(menu instanceof NativeCraftingMenu target) || !target.siu$hasRecipeTarget()
                || !nativeHandlerName(handler).equals(target.siu$craftTransferHandler())) return null;
        var player = Minecraft.getInstance().player;
        var rect = layout.getRecipeTransferButtonArea();
        if (player == null || rect.getWidth() <= 0 || rect.getHeight() <= 0) return null;
        var recipe = layout.getRecipe();
        var original = layout.getRecipeSlotsView();
        boolean storage = menu instanceof McJtyWindows.StorageList;
        boolean pattern = storage || handler.getClass().getName().equals(UNIVERSAL);
        var slots = pattern ? itemPattern(original, storage) : original;
        if (slots == null) return null;
        var preview = handler.transferRecipe(menu, recipe, slots, player, false, false);
        if (preview != null && preview.getType() == IRecipeTransferError.Type.INTERNAL) return null;
        boolean ready = preview == null || preview.getType().allowsTransfer;
        // Occultism permits a partial fill even when some ingredients are unavailable.
        var action = new RecipeBrowserNativeTransfer.Action(ready, () -> List.of(ready
            ? Component.translatable("jei.tooltip.transfer")
            : Component.translatable("jei.tooltip.error.recipe.transfer.missing").withStyle(net.minecraft.ChatFormatting.RED)),
            maximum -> {
                if (ready && player == Minecraft.getInstance().player && target.siu$hasRecipeTarget()
                        && (!pattern || itemPattern(slots, false) != null))
                    target.siu$invokeRecipeTransfer(() ->
                        handler.transferRecipe(menu, recipe, slots, player, maximum, true));
            });
        return new RecipeBrowserTransferPlan(new RecipeBrowserTransferRect(rect.getX(), rect.getY(),
            rect.getWidth(), rect.getHeight()), List.of(), List.of(), action);
    }
}
