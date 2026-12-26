package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.compat.nativewindows.LegacyCraftingRefill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remember only this result slot's last 3x3 recipe. Closing the workbench
 * releases the snapshots without a global player or recipe cache. */
@Mixin(ResultSlot.class)
abstract class CraftingTweaksRecipeMixin implements LegacyCraftingRefill {
    @Shadow @Final private CraftingContainer craftSlots;
    @Unique private ItemStack[] siu$recipe;

    @Inject(method = "onTake", at = @At("HEAD"), require = 1)
    private void siu$remember(Player player, ItemStack result, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer) || craftSlots.getWidth() != 3 || craftSlots.getHeight() != 3) return;
        if (siu$recipe == null) siu$recipe = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            var item = craftSlots.getItem(i);
            if (item.isEmpty()) siu$recipe[i] = ItemStack.EMPTY;
            else if (siu$recipe[i] == null || !ItemStack.isSameItemSameTags(item, siu$recipe[i]))
                siu$recipe[i] = item.copyWithCount(1);
        }
    }

    @Override public boolean siu$refill(ServerPlayer player, CraftingMenu table, boolean stack) {
        if ((Object) this != table.getSlot(0) || table.getSlot(1).container != craftSlots) return false;
        if (siu$recipe == null) return true;
        for (int i = 0; i < 9; i++) {
            var cell = table.getSlot(i + 1);
            var ingredient = siu$recipe[i];
            if (cell.hasItem() && !ItemStack.isSameItemSameTags(cell.getItem(), ingredient)) {
                if (!cell.mayPickup(player)) continue;
                // Return obsolete inputs to matching stacks before empty cells.
                // Never drop an item or displace the cursor if the bag is full.
                siu$returnInput(player, table, cell, true);
                if (cell.hasItem()) siu$returnInput(player, table, cell, false);
                if (cell.hasItem()) continue;
            }
            if (ingredient.isEmpty()) continue;
            for (var source : table.slots) {
                if (source.container != player.getInventory() || !source.isActive() || !source.mayPickup(player)
                        || !ItemStack.isSameItemSameTags(source.getItem(), ingredient)
                        || DesktopItemSources.isSlotLocked(player, source)) continue;
                cell.safeInsert(source.getItem(), stack ? source.getItem().getCount() : 1);
                if (!source.hasItem()) source.set(ItemStack.EMPTY);
                else source.setChanged();
                break;
            }
        }
        return true;
    }

    @Unique
    private static void siu$returnInput(ServerPlayer player, CraftingMenu table, Slot cell, boolean merge) {
        for (var target : table.slots) {
            if (target.container != player.getInventory() || !target.isActive() || target.hasItem() != merge
                    || DesktopItemSources.isSlotLocked(player, target)) continue;
            target.safeInsert(cell.getItem());
            if (!cell.hasItem()) break;
        }
        if (!cell.hasItem()) cell.set(ItemStack.EMPTY);
        else cell.setChanged();
    }
}
