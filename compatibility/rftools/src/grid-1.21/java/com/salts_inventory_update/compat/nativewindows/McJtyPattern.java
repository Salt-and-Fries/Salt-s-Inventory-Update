package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

final class McJtyPattern {
    static final String TILE_GETTER = "getBe";

    private McJtyPattern() {}

    static McJtyGrid.Pattern decode(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var input = NativePayloads.buffer(context.data(), context.player().registryAccess());
        try {
            return McJtyGrid.read(input, input.readVarInt(), () -> ItemStack.OPTIONAL_STREAM_CODEC.decode(input), false);
        } finally {
            input.release();
        }
    }

    static boolean matches(ServerLevel level, List<ItemStack> cells) {
        var input = CraftingInput.of(3, 3, cells.subList(1, 10));
        var recipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        return recipe.isPresent() && ItemStack.matches(cells.get(0), recipe.get().value().assemble(input, level.registryAccess()));
    }
}
