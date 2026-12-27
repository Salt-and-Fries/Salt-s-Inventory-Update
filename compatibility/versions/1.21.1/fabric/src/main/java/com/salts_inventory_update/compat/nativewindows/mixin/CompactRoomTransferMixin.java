package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.CompactMachineRooms;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The upgrade handler assigns a UUID when accepting an item. Route through
 * the actual slots, and return the original stack only after real progress. */
@Pseudo
@Mixin(targets = "dev.compactmods.machines.room.ui.upgrades.RoomUpgradeMenu", remap = false)
abstract class CompactRoomTransferMixin extends AbstractContainerMenu implements CompactMachineRooms.Hosted {
    @Unique private Predicate<ServerPlayer> siu$roomValid;

    protected CompactRoomTransferMixin(MenuType<?> type, int id) { super(type, id); }

    @Override public void siu$bindRoom(Predicate<ServerPlayer> valid) { siu$roomValid = valid; }

    // Upstream always returns true. Keep any stricter publisher check and the ordinary native path.
    @Inject(method = "stillValid", at = @At("RETURN"), cancellable = true)
    private void siu$checkRoom(Player player, CallbackInfoReturnable<Boolean> valid) {
        if (siu$roomValid != null && player instanceof ServerPlayer server && !siu$roomValid.test(server))
            valid.setReturnValue(false);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void siu$moveUpgrade(Player player, int index, CallbackInfoReturnable<ItemStack> result) {
        // The publisher returns the remainder, which asks vanilla to repeat
        // a rejected move and leaves a partial transfer in the source slot.
        result.setReturnValue(ItemStack.EMPTY);
        var slot = getSlot(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return;
        var stack = slot.getItem();
        var before = stack.copy();
        int firstPlayer = slots.size() - 36;
        boolean moved = index < firstPlayer
                ? moveItemStackTo(stack, firstPlayer, slots.size(), true)
                : moveItemStackTo(stack, 0, firstPlayer, false);
        if (!moved || stack.getCount() == before.getCount()) return;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        result.setReturnValue(before);
    }
}
