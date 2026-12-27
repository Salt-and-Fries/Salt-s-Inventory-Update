package com.salts_inventory_update.compat.ae2.mixin;

import appeng.integration.modules.itemlists.TransferHelper;
import appeng.menu.me.items.CraftingTermMenu;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Expose the publisher's preview without painting a second tooltip over the desktop. */
@Pseudo
@Mixin(targets = "appeng.client.integrations.jei.transfer.UseCraftingRecipeTransfer$ErrorRenderer", remap = false)
abstract class CraftingFeedbackMixin implements NativeRecipeMenu.IngredientFeedback {
    @Shadow public abstract CraftingTermMenu.MissingIngredientSlots indices();
    @Shadow public abstract boolean craftMissing();

    @Override public List<Component> siu$tooltip() {
        return TransferHelper.createCraftingTooltip(indices(), craftMissing(), true);
    }

    @Override public List<Integer> siu$missingSlots() { return List.copyOf(indices().missingSlots()); }
    @Override public List<Integer> siu$craftableSlots(List<?> inputs) {
        return List.copyOf(indices().craftableSlots());
    }
}
