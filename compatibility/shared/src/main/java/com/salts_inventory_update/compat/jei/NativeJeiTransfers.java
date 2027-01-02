package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferRect;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingJei;
import java.util.List;
import java.util.function.Function;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** Invoke approved network and pattern providers through JEI's own handler and preview. */
final class NativeJeiTransfers {
    private NativeJeiTransfers() {}

    static @Nullable RecipeBrowserTransferPlan plan(RecipeBrowserAccess access, RecipeBrowserRecipe card,
            AbstractContainerMenu menu, IRecipeTransferHandler<AbstractContainerMenu, Object> handler,
            Function<IRecipeTransferError, List<Component>> tooltip, Function<IRecipeTransferError, RecipeBrowserNativeTransfer.TransferOverlay> overlay) {
        if (!(menu instanceof NativeRecipeMenu.Network target) || !target.siu$hasRecipeTarget()) return null;
        String name = NativeCraftingJei.nativeHandlerName(handler);
        if (!target.siu$acceptsRecipeHandler(name)) return null;
        var player = Minecraft.getInstance().player;
        var layout = (IRecipeLayoutDrawable<?>) card.layout();
        var rect = layout.getRecipeTransferButtonArea();
        if (player == null || rect.getWidth() <= 0 || rect.getHeight() <= 0) return null;
        var slots = layout.getRecipeSlotsView();
        var recipe = layout.getRecipe();
        // The native handler knows the network and virtual pattern slots.
        // JEI's preview never performs transfers or sends an action.
        var preview = handler.transferRecipe(menu, recipe, slots, player, false, false);
        if (preview != null && preview.getType() == IRecipeTransferError.Type.INTERNAL) return null;
        boolean enabled = preview == null || preview.getType().allowsTransfer;
        var feedback = preview == null ? null : new RecipeBrowserNativeTransfer.Feedback(
                preview.getButtonHighlightColor(), preview instanceof NativeRecipeMenu.IngredientFeedback detail
                        ? slotHighlights(access, card, detail, slots.getSlotViews(RecipeIngredientRole.INPUT)) : overlay.apply(preview));
        var action = new RecipeBrowserNativeTransfer.Action(enabled,
                () -> nativeTransferTooltip(preview, name, tooltip), maximum -> {
            if (!enabled || player != Minecraft.getInstance().player || !target.siu$hasRecipeTarget()) return;
            target.siu$invokeRecipeTransfer(() ->
                    handler.transferRecipe(menu, recipe, slots, player, maximum, true));
        }, feedback);
        return new RecipeBrowserTransferPlan(new RecipeBrowserTransferRect(rect.getX(), rect.getY(),
                rect.getWidth(), rect.getHeight()), List.of(), List.of(), action);
    }

    private static RecipeBrowserNativeTransfer.TransferOverlay slotHighlights(RecipeBrowserAccess access,
            RecipeBrowserRecipe recipe, NativeRecipeMenu.IngredientFeedback preview, List<?> inputs) {
        var missing = preview.siu$missingSlots();
        var craftable = preview.siu$craftableSlots(inputs);
        return (graphics, x, y, mouseX, mouseY) -> {
            // JEI slot coordinates are relative to the recipe. Use the same missing
            // and craftable colors as AE2, leaving tooltip placement to the desktop.
            var pose = graphics.pose();
            pose.pushMatrix();
            try {
                pose.translate(x, y);
                // The recipe origin is now (0, 0). Passing screen coordinates here
                // would offset both overlays again on adapters that position the pose.
                access.renderRecipeSlotHighlights(graphics, recipe, 0, 0, missing, 0x66ff0000);
                access.renderRecipeSlotHighlights(graphics, recipe, 0, 0, craftable, 0x400000ff);
            } finally {
                pose.popMatrix();
                // The adapter positions the same drawable that JEI uses for hit tests.
                ((IRecipeLayoutDrawable<?>) recipe.layout()).setPosition(x, y);
            }
        };
    }

    private static List<Component> nativeTransferTooltip(@Nullable IRecipeTransferError preview, String handler,
            Function<IRecipeTransferError, List<Component>> tooltip) {
        if (preview instanceof NativeRecipeMenu.IngredientFeedback detail) return detail.siu$tooltip();
        if (preview != null) {
            var lines = tooltip.apply(preview);
            if (!lines.isEmpty()) return lines;
        }
        var label = Component.translatable(handler.endsWith(".EncodePatternTransferHandler")
                ? "ae2.rei_jei_integration.encode_pattern" : "jei.tooltip.transfer");
        if (preview != null && !preview.getType().allowsTransfer) label.withStyle(net.minecraft.ChatFormatting.RED);
        return List.of(label);
    }
}
