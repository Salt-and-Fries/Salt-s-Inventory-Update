package com.salts_inventory_update.mixin;

import com.salts_inventory_update.internal.desktop.MouseHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class MouseHandInventoryMixin implements MouseHand {
    @Shadow @Final public Player player;
    @Unique private boolean salts_inventory_update$usingCursor;
    @Unique private boolean salts_inventory_update$usingCursorItem;

    @Override public boolean salts_inventory_update$usingCursorItem() { return this.salts_inventory_update$usingCursorItem; }
    @Override public void salts_inventory_update$usingCursorItem(boolean using) { this.salts_inventory_update$usingCursorItem = using; }

    @Override public boolean salts_inventory_update$mouseHand() { return this.salts_inventory_update$usingCursor; }
    @Override public void salts_inventory_update$mouseHand(boolean active) { this.salts_inventory_update$usingCursor = active; }

    @Inject(method = "getSelected", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$heldCursor(CallbackInfoReturnable<ItemStack> cir) {
        if (this.salts_inventory_update$usingCursor) cir.setReturnValue(this.player.inventoryMenu.getCarried());
    }

    // Vanilla reads the list directly in these paths, bypassing getSelected().
    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$cursorSpeed(BlockState block, CallbackInfoReturnable<Float> cir) {
        if (this.salts_inventory_update$usingCursor)
            cir.setReturnValue(this.player.inventoryMenu.getCarried().getDestroySpeed(block));
    }

    @Inject(method = "removeFromSelected", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$dropCursor(boolean all, CallbackInfoReturnable<ItemStack> cir) {
        if (!this.salts_inventory_update$usingCursor) return;
        var cursor = this.player.inventoryMenu.getCarried();
        cir.setReturnValue(cursor.isEmpty() ? ItemStack.EMPTY : cursor.split(all ? cursor.getCount() : 1));
    }

    @Redirect(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Inventory;selected:I"))
    private int salts_inventory_update$noSelectedTick(Inventory inventory) {
        return this.salts_inventory_update$usingCursor ? -1 : inventory.selected;
    }
}
