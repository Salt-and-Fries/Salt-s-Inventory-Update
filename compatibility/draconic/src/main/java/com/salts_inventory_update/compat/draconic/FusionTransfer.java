package com.salts_inventory_update.compat.draconic;

import com.brandon3055.draconicevolution.api.crafting.IFusionRecipe;
import com.brandon3055.draconicevolution.blocks.tileentity.TileFusionCraftingInjector;
import com.brandon3055.draconicevolution.inventory.FusionCraftingCoreMenu;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * DE's transfer helper empties the live core before it can discover that a
 * later stack will not fit. Simulate the same return order on unlocked cells
 * first, then reserve complete crafts before committing any changes.
 */
final class FusionTransfer {
    private final ItemStack[] inventory = new ItemStack[36];
    private final int[] reserved = new int[36];
    private final int stackLimit;

    private FusionTransfer(FusionCraftingCoreMenu menu) {
        var player = menu.player;
        var slots = player.getInventory();
        stackLimit = slots.getMaxStackSize();
        for (int i = 0; i < inventory.length; i++) {
            if (!DesktopItemSources.isInventorySlotLocked(player, i)) inventory[i] = slots.getItem(i).copy();
        }
    }

    static boolean move(FusionCraftingCoreMenu menu, IFusionRecipe recipe, boolean maximum) {
        var core = menu.tile;
        if (core.isRemoved() || core.getLevel() != menu.player.level()
                || menu.player.level().getBlockEntity(core.getBlockPos()) != core) return false;
        var inputs = recipe.fusionIngredients();
        var injectors = new ArrayList<TileFusionCraftingInjector>();
        var seen = new HashSet<TileFusionCraftingInjector>();
        var plan = new FusionTransfer(menu);
        if (!plan.store(core.getCatalystStack()) || !plan.store(core.getOutputStack())) return false;
        for (var attached : core.getInjectors()) {
            if (!(attached instanceof TileFusionCraftingInjector injector) || !seen.add(injector)
                    || injector.getLevel() != core.getLevel() || !injector.validate() || injector.getCore() != core
                    || !plan.store(injector.getInjectorStack())) return false;
            injectors.add(injector);
        }
        injectors.sort(Comparator.comparingInt((TileFusionCraftingInjector i) -> i.getInjectorTier().index).reversed());
        if (inputs.size() > injectors.size()) return false;
        var target = new Feed[inputs.size() + 1];
        target[0] = new Feed(recipe.getCatalyst(), true, core.itemHandler.getSlotLimit(0));
        for (int i = 0; i < inputs.size(); i++) {
            var injector = injectors.get(i);
            if (injector.getInjectorTier().index < recipe.getRecipeTier().index) return false;
            var input = inputs.get(i);
            int limit = injector.singleItem.get() ? 1 : injector.itemHandler.getSlotLimit(0);
            target[i + 1] = new Feed(input.get(), input.consume(), limit);
        }
        int crafts = 0;
        while (crafts < (maximum ? 64 : 1) && plan.reserveCraft(target)) crafts++;
        if (crafts == 0) return false;

        if (!core.itemHandler.isItemValid(0, target[0].stack)) return false;
        for (int i = 0; i < inputs.size(); i++) {
            if (!injectors.get(i).itemHandler.isItemValid(0, target[i + 1].stack)) return false;
        }

        var slots = menu.player.getInventory();
        for (int i = 0; i < plan.inventory.length; i++) {
            var stack = plan.inventory[i];
            if (stack != null && !ItemStack.matches(stack, slots.getItem(i))) slots.setItem(i, stack);
        }
        if (!core.getOutputStack().isEmpty()) core.setOutputStack(ItemStack.EMPTY);
        if (!ItemStack.matches(target[0].stack, core.getCatalystStack())) core.setCatalystStack(target[0].stack);
        for (int i = 0; i < injectors.size(); i++) {
            var injector = injectors.get(i);
            var next = i < inputs.size() ? target[i + 1].stack : ItemStack.EMPTY;
            if (!ItemStack.matches(next, injector.getInjectorStack())) injector.setInjectorStack(next);
        }
        slots.setChanged();
        core.inventoryChanged();
        return true;
    }

    private boolean store(ItemStack stack) {
        if (stack.isEmpty()) return true;
        int count = stack.getCount();
        int limit = Math.min(stackLimit, stack.getMaxStackSize());
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < inventory.length; i++) {
                var slot = inventory[i];
                if (slot == null || slot.isEmpty() != (pass == 1)) continue;
                if (!slot.isEmpty() && !DraconicVersion.same(stack, slot)) continue;
                int accepted = Math.min(count, limit - slot.getCount());
                if (accepted <= 0) continue;
                inventory[i] = stack.copyWithCount(slot.getCount() + accepted);
                count -= accepted;
                if (count == 0) return true;
            }
        }
        return false;
    }

    private boolean reserveCraft(Feed[] target) {
        Arrays.fill(reserved, 0);
        for (var feed : target) if (!reserve(feed)) return false;
        for (int i = 0; i < inventory.length; i++) {
            if (reserved[i] > 0) inventory[i].shrink(reserved[i]);
        }
        for (var feed : target) feed.stack = feed.pending;
        return true;
    }

    private boolean reserve(Feed feed) {
        if (!feed.consume && !feed.stack.isEmpty()) return true;
        int units = DraconicVersion.units(feed.ingredient);
        int count = feed.stack.getCount();
        if (units < 1 || units > feed.limit - count) return false;
        for (int i = 0; i < inventory.length; i++) {
            var candidate = inventory[i];
            if (candidate == null || candidate.getCount() <= reserved[i] || count + units > candidate.getMaxStackSize()
                    || (count > 0 && !DraconicVersion.same(candidate, feed.stack))
                    || !feed.ingredient.test(candidate.copyWithCount(units))) continue;
            int left = units;
            for (int j = i; j < inventory.length && left > 0; j++) {
                if (inventory[j] != null && DraconicVersion.same(candidate, inventory[j]))
                    left -= inventory[j].getCount() - reserved[j];
            }
            if (left > 0) continue;
            left = units;
            for (int j = i; j < inventory.length && left > 0; j++) {
                if (inventory[j] == null || !DraconicVersion.same(candidate, inventory[j])) continue;
                int amount = Math.min(left, inventory[j].getCount() - reserved[j]);
                reserved[j] += amount;
                left -= amount;
            }
            feed.pending = candidate.copyWithCount(count + units);
            return true;
        }
        return false;
    }

    private static final class Feed {
        final Ingredient ingredient;
        final boolean consume;
        final int limit;
        ItemStack stack = ItemStack.EMPTY;
        ItemStack pending = ItemStack.EMPTY;

        Feed(Ingredient ingredient, boolean consume, int limit) {
            this.ingredient = ingredient;
            this.consume = consume;
            this.limit = limit;
        }
    }
}
