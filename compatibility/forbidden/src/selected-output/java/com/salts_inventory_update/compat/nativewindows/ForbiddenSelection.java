package com.salts_inventory_update.compat.nativewindows;

import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedOutput;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import net.minecraft.server.level.ServerPlayer;

final class ForbiddenSelection {
    private ForbiddenSelection() {}

    static void refreshChoices(MaterialStorage storage, MaterialStorage snapshot) {
        storage.copyFrom(snapshot);
    }

    static boolean valid(SelectedSlotState state, ClibanoMenu menu, ServerPlayer player) {
        var choice = state.getSelected().orElse(null);
        if (choice == null) return true;
        if (choice instanceof SelectedOutput.Material material)
            return menu.getStoredMaterials().getAll().stream().anyMatch(m -> m.type().equals(material.type()));
        return choice instanceof SelectedOutput.Alloy alloy && player.level().recipeAccess().byKey(alloy.recipe())
                .filter(recipe -> recipe.value() instanceof ClibanoAlloyingRecipe).isPresent();
    }
}
