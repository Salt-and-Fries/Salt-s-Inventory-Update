package com.salts_inventory_update.compat.ae2.mixin;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.ae2.server.CurioTerminals;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** AE2 26.2.1 converts the resource to a new stack. Never write charge or terminal choices into a copy. */
@Mixin(targets = "appeng.menu.locator.CuriosItemLocator", remap = false)
abstract class CuriosItemLocatorMixin {
    @Shadow @Final private int curioSlot;

    @Inject(method = "locateItem", at = @At("RETURN"), cancellable = true)
    private void salts$equippedStack(Player player, CallbackInfoReturnable<ItemStack> result) {
        var snapshot = result.getReturnValue();
        if (!snapshot.isEmpty() && DesktopEnvironment.isModLoaded("curios"))
            result.setReturnValue(CurioTerminals.resolve(player, curioSlot, snapshot));
    }
}
