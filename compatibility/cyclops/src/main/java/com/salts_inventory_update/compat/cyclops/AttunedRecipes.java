package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.cyclopscore.helper.ValueNotifierHelpers;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integratedcrafting.api.recipe.RecipeKey;
import org.cyclops.integratedcrafting.inventory.container.ContainerPartInterfaceCraftingAttunedRecipes;

/** Only the two editable notifications belong to the attuned recipe picker. */
final class AttunedRecipes {
    private AttunedRecipes() {}

    static boolean allows(AbstractContainerMenu menu, ValueNotifyPacket packet) {
        if (!(menu instanceof ContainerPartInterfaceCraftingAttunedRecipes editor)) return false;
        var fields = (ValueFields) packet;
        var values = fields.siu$value();
        if (values.size() != 1 || !(values.get(ValueNotifierHelpers.KEY) instanceof CompoundTag data)
                || !(data.get("seq") instanceof IntTag)) return false;
        var state = editor.getPartState();
        if (state == null) return false;
        var recipes = state.getAllRecipes();
        if (fields.siu$valueId() == editor.getToggleRecipeValueId()) {
            if (data.size() != 3 || !(data.get("key") instanceof CompoundTag key)
                    || !(ByteTag.ZERO.equals(data.get("enabled")) || ByteTag.ONE.equals(data.get("enabled"))))
                return false;
            var selected = RecipeKey.deserialize(key);
            for (var recipe : recipes) if (selected.equals(state.getRecipeKey(recipe))) return true;
            return false;
        }
        if (fields.siu$valueId() != editor.getBulkActionValueId() || data.size() != 4
                || !(data.get("action") instanceof IntTag action) || !(data.get("version") instanceof IntTag version)
                || CyclopsInt.get(version) != state.getRecipesVersion()
                || !(data.get("indexes") instanceof IntArrayTag indexes) || indexes.size() > recipes.size()) return false;
        int operation = CyclopsInt.get(action);
        if (operation != ContainerPartInterfaceCraftingAttunedRecipes.BULK_ACTION_ENABLE
                && operation != ContainerPartInterfaceCraftingAttunedRecipes.BULK_ACTION_DISABLE
                && operation != ContainerPartInterfaceCraftingAttunedRecipes.BULK_ACTION_INVERT) return false;
        for (int index : indexes.getAsIntArray()) if (index < 0 || index >= recipes.size()) return false;
        return true;
    }
}
