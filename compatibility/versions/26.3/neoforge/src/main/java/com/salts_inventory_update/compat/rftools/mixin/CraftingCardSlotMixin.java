package com.salts_inventory_update.compat.rftools.mixin;

import com.salts_inventory_update.compat.rftools.LockedCardSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * RFTools Base 9.0.4 wraps the selected hotbar cell in a BaseSlot, but
 * PlayerInventoryWrapper cannot supply the IndexModifier required by
 * McJtyLib 11.0.6. Intercept only the publisher's locked-cell branch.
 */
@Pseudo
@Mixin(targets = "mcjty.rftoolsbase.modules.crafting.items.CraftingCardContainer", remap = false)
abstract class CraftingCardSlotMixin {
    @Inject(method = "createSlot", at = @At(value = "NEW",
            target = "mcjty/rftoolsbase/modules/crafting/items/CraftingCardContainer$1"), cancellable = true)
    private void siu$lockCard(@Coerce Object factory, Player player, @Coerce Object inventory,
                              int index, int x, int y, @Coerce Object type, CallbackInfoReturnable<Slot> result) {
        result.setReturnValue(new LockedCardSlot(player, index, x, y));
    }
}
