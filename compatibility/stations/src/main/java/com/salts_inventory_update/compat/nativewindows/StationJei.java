package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferRect;
import java.util.List;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** JECT plans ingredients across the persistent grid, player and adjacent inventories. */
public final class StationJei {
    private StationJei() {}

    public static boolean supports(AbstractContainerMenu menu) {
        return menu instanceof StationTarget target && target.siu$hasRecipeTarget();
    }

    public static @Nullable RecipeBrowserTransferPlan plan(AbstractContainerMenu menu, IRecipeLayoutDrawable<?> layout,
            IRecipeTransferHandler<AbstractContainerMenu, Object> handler) {
        if (!handler.getClass().getName().equals(StationSupport.ROOT + "integration.jei.StationTransferHandler")
                || !supports(menu)) return null;
        var player = Minecraft.getInstance().player;
        var rect = layout.getRecipeTransferButtonArea();
        if (player == null || rect.getWidth() <= 0 || rect.getHeight() <= 0) return null;
        var recipe = layout.getRecipe();
        var slots = layout.getRecipeSlotsView();
        var preview = handler.transferRecipe(menu, recipe, slots, player, false, false);
        if (preview != null && preview.getType() == IRecipeTransferError.Type.INTERNAL) return null;
        boolean ready = preview == null || preview.getType().allowsTransfer;
        // This handler's sole user-facing error is JEI's missing ingredients translation.
        var action = new RecipeBrowserNativeTransfer.Action(ready, () -> List.of(ready
            ? Component.translatable("jei.tooltip.transfer")
            : Component.translatable("jei.tooltip.error.recipe.transfer.missing").withStyle(net.minecraft.ChatFormatting.RED)),
            maximum -> {
                if (ready && player == Minecraft.getInstance().player && supports(menu))
                    ((StationTarget) menu).siu$invokeRecipeTransfer(() ->
                        handler.transferRecipe(menu, recipe, slots, player, maximum, true));
            });
        return new RecipeBrowserTransferPlan(new RecipeBrowserTransferRect(rect.getX(), rect.getY(),
            rect.getWidth(), rect.getHeight()), List.of(), List.of(), action);
    }
}
