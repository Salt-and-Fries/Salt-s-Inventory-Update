package com.salts_inventory_update.mixin;

import com.salts_inventory_update.internal.desktop.MouseHand;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class MouseHandPlayerMixin {
    // Only the MAINHAND write. Keep vanilla's verification and equipment callbacks, including
    // a replacement after the original stack has already been consumed (e.g. empty bucket).
    @Redirect(method = "setItemSlot", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/core/NonNullList;set(ILjava/lang/Object;)Ljava/lang/Object;"))
    private Object salts_inventory_update$replaceHeldCursor(NonNullList<ItemStack> items, int index, Object stack) {
        var player = (Player) (Object) this;
        if (!MouseHand.active(player)) return items.set(index, (ItemStack) stack);
        var old = player.inventoryMenu.getCarried();
        player.inventoryMenu.setCarried((ItemStack) stack);
        return old;
    }
}
