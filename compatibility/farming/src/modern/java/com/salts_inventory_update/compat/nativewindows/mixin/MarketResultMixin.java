package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.MarketSessions;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.blay09.mods.farmingforblockheads.menu.MarketMenu", remap = false)
abstract class MarketResultMixin implements MarketSessions.Catalog {
    @Shadow private List<RecipeDisplayEntry> recipes;

    @Override public List<RecipeDisplayEntry> siu$recipes() { return recipes; }

    // Leave result delivery to this menu's synchronizer. A vanilla set-slot
    // packet cannot address a detached session.
    @Inject(method = "slotChangedMarket", cancellable = true, require = 1,
            at = @At(value = "INVOKE", remap = true, target =
                    "Lnet/minecraft/world/inventory/AbstractContainerMenu;setRemoteSlot(ILnet/minecraft/world/item/ItemStack;)V"))
    private static void siu$sessionResult(CallbackInfo ci, @Local(argsOnly = true) AbstractContainerMenu menu,
                                          @Local(argsOnly = true) Player player) {
        if (DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) ci.cancel();
    }
}
