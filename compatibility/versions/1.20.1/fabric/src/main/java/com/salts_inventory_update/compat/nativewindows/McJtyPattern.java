package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

final class McJtyPattern {
    static final String TILE_GETTER = "getTe";

    private McJtyPattern() {}

    static McJtyGrid.Pattern decode(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var input = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            return McJtyGrid.read(input, input.readInt(), input::readItem, true);
        } finally {
            input.release();
        }
    }

    // A transient crafting container notifies its parent on each write. Never
    // publish intermediate recipe samples to the live storage menu.
    private static final class PreviewMenu extends AbstractContainerMenu {
        PreviewMenu() { super(null, -1); }

        @Override public boolean stillValid(Player player) { return false; }
        @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    }

    static boolean matches(ServerLevel level, List<ItemStack> cells) {
        var input = new TransientCraftingContainer(new PreviewMenu(), 3, 3);
        for (int i = 0; i < 9; i++) input.setItem(i, cells.get(i + 1));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        return recipe.isPresent() && ItemStack.matches(cells.get(0), recipe.get().assemble(input, level.registryAccess()));
    }
}
