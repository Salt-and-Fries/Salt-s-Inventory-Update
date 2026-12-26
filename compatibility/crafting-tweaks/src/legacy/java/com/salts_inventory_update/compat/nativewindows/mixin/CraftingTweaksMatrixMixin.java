package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.CraftingGridActions;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Both legacy publishers inherit the one-line Slot.container lookup from
 * CraftingGrid. Implement it on their concrete data-driven grid because
 * Forge's mixin processor does not support injecting into an interface. */
@Pseudo
@Mixin(targets = "net.blay09.mods.craftingtweaks.api.impl.DefaultCraftingGrid", remap = false)
abstract class CraftingTweaksMatrixMixin {
    @Shadow public abstract int getGridStartSlot(Player player, AbstractContainerMenu menu);

    public Container getCraftingMatrix(Player player, AbstractContainerMenu menu) {
        var inventory = CraftingGridActions.activeMatrix(menu);
        return inventory != null ? inventory : menu.getSlot(getGridStartSlot(player, menu)).container;
    }
}
