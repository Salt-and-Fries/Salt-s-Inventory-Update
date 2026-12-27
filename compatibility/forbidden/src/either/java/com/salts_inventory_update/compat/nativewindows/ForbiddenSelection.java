package com.salts_inventory_update.compat.nativewindows;

import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import net.minecraft.server.level.ServerPlayer;

final class ForbiddenSelection {
    private ForbiddenSelection() {}

    static void refreshChoices(MaterialStorage storage, MaterialStorage snapshot) {
        // 26.1 and 26.2 retain each discovered material, including an empty
        // one. Inserting zero also creates the row in its original position.
        for (var material : snapshot.getAll())
            storage.insert(material.type(), material.amount() - storage.getAmount(material.type()));
    }

    static boolean valid(SelectedSlotState state, ClibanoMenu menu, ServerPlayer player) {
        return state.getSelected().isEmpty() || state.getSelected().get().map(
                material -> menu.getStoredMaterials().getAll().stream().anyMatch(m -> m.type().equals(material)),
                key -> player.level().recipeAccess().byKey(key)
                        .filter(recipe -> recipe.value() instanceof ClibanoAlloyingRecipe).isPresent());
    }
}
