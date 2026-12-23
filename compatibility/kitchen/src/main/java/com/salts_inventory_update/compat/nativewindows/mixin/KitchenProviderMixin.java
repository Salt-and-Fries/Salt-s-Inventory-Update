package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.KitchenSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The anonymous original provider captures the stack before Balm wraps it.
 * Its screen opening data still has object identity here, before encoding. */
@Pseudo
@Mixin(targets = "net.blay09.mods.cookingforblockheads.item.ItemRecipeBook$1", remap = false)
abstract class KitchenProviderMixin {
    @Shadow public abstract ItemStack getScreenOpeningData(ServerPlayer player);

    @Inject(method = "createMenu", at = @At("RETURN"), require = 1)
    private void siu$owner(int id, Inventory inventory, Player player, CallbackInfoReturnable<AbstractContainerMenu> result) {
        if (player instanceof ServerPlayer server && result.getReturnValue() instanceof KitchenSessions.Book book)
            book.siu$source(getScreenOpeningData(server));
    }
}
