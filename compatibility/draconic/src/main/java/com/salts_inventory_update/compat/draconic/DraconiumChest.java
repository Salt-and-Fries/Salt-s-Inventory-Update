package com.salts_inventory_update.compat.draconic;

import com.brandon3055.draconicevolution.inventory.DraconiumChestMenu;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopTransferDecision;
import com.salts_inventory_update.api.server.desktop.DesktopTransferHandler;
import com.salts_inventory_update.api.server.desktop.DesktopTransferRequest;
import com.salts_inventory_update.api.server.desktop.DesktopTransferRequirement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;

/** Both chest work areas share the original menu but have independent recipes. */
public final class DraconiumChest implements DesktopTransferHandler<AbstractContainerMenu, Void> {
    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof DraconiumChestMenu;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        prepare((DraconiumChestMenu) context.menu());
    }

    static void prepare(DraconiumChestMenu menu) {
        // Neo's CraftingInventoryWrapper reports the full handler size. Its
        // tenth entry is the output again, exposed as an ordinary input with
        // no onTake. Keep the wire index but exclude it from every item path.
        if (menu.craftIn.size() == 10) menu.craftIn.getSlot(9)
                .setEnabled(false).setCanRemove((player, stack) -> false)
                .setValidator(stack -> false).setStackLimit(stack -> 0);
    }

    /**
     * CCL stops at the first destination zone that accepts anything and
     * consumes the entire recipe even on a partial move. Check that zone
     * before allowing native result handling, including its onTake callback.
     */
    public static boolean canMoveResult(DraconiumChestMenu menu) {
        var result = menu.craftResultSlot.getItem();
        if (result.isEmpty()) return false;
        for (int zone : menu.craftOut.quickMoveTo) {
            int remaining = result.getCount();
            int firstEmpty = -1;
            for (var target : menu.zonedSlots.get(zone)) {
                var current = target.getItem();
                if (current.isEmpty()) {
                    if (firstEmpty < 0 && target.mayPlace(result)) {
                        firstEmpty = zone == 0 && DesktopItemSources.isInventorySlotLocked(menu.player, target.getContainerSlot())
                                ? 0 : Math.min(target.getMaxStackSize(result), result.getMaxStackSize());
                    }
                } else if (DraconicVersion.same(current, result)) {
                    int room = Math.min(target.getMaxStackSize(result), result.getMaxStackSize()) - current.getCount();
                    if (room > 0 && zone == 0 && DesktopItemSources.isInventorySlotLocked(menu.player, target.getContainerSlot()))
                        return false;
                    remaining -= Math.max(0, room);
                    if (remaining <= 0) return true;
                }
            }
            if (firstEmpty >= 0) return firstEmpty >= remaining;
            if (remaining < result.getCount()) return false;
        }
        return false;
    }

    @Override public DesktopTransferDecision validateTransfer(DesktopTransferRequest<AbstractContainerMenu, Void> request) {
        var session = request.session();
        if (!(session.menu() instanceof DraconiumChestMenu menu) || !session.visible()
                || menu.player != session.player() || !session.carriedStack().isEmpty()
                || !menu.stillValid(session.player())) return DesktopTransferDecision.denied("inactive chest");
        var recipe = request.recipe();
        boolean smelting = recipe instanceof SmeltingRecipe;
        if (!smelting && !(recipe instanceof CraftingRecipe)) return DesktopTransferDecision.unsupported();
        var ingredients = recipe.getIngredients();
        int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
        if (width < 1 || width > 3 || ingredients.size() > (smelting ? 1 : width * 3))
            return DesktopTransferDecision.unsupported();
        // JEI maps the single smelting input to the first furnace cell.
        // Preserve the other four independent stacks already being smelted.
        var requirements = new ArrayList<DesktopTransferRequirement>();
        var grid = new ArrayList<Integer>();
        var group = smelting ? menu.furnaceInputs : menu.craftIn;
        for (int i = 0; i < (smelting ? 1 : 9); i++) {
            // SlotItemHandler also declares its own private handler index.
            Slot destination = group.getSlot(i);
            grid.add(destination.index);
        }
        for (int i = 0; i < ingredients.size(); i++) {
            var ingredient = ingredients.get(i);
            if (ingredient.isEmpty()) continue;
            var options = available(menu, ingredient);
            if (options.isEmpty()) return DesktopTransferDecision.denied("missing chest ingredient");
            requirements.add(new DesktopTransferRequirement(grid.get(i / width * 3 + i % width), 1, options));
        }
        return requirements.isEmpty() ? DesktopTransferDecision.unsupported()
                : DesktopTransferDecision.allowed(requirements, grid, 64);
    }

    private static List<ItemStack> available(DraconiumChestMenu menu, Ingredient ingredient) {
        // Resolve real variants against the server ingredient. This also
        // handles large tags without sending every possible item to Core.
        var choices = new ArrayList<ItemStack>();
        for (var group : List.of(menu.chestInv, menu.main, menu.hotBar, menu.craftIn, menu.furnaceInputs)) {
            for (var slot : group.slots()) {
                var stack = slot.getItem();
                if (!slot.isActive() || stack.isEmpty() || !ingredient.test(stack) || !slot.mayPickup(menu.player)
                        || choices.stream().anyMatch(choice -> DraconicVersion.same(choice, stack))) continue;
                choices.add(stack.copyWithCount(1));
                if (choices.size() == 32) return choices;
            }
        }
        return choices;
    }
}
