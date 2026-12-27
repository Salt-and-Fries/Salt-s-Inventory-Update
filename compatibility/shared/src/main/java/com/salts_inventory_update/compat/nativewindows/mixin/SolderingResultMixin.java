package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.salts_inventory_update.compat.nativewindows.SolderingPreview;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"commoble.morered.soldering.SolderingResultSlot",
        "net.commoble.morered.soldering.SolderingResultSlot"}, remap = false)
abstract class SolderingResultMixin implements SolderingPreview.Result {
    @Unique private SolderingPreview siu$preview;

    @Override public void salts_inventory_update$watchRecipe(AbstractContainerMenu menu, ServerPlayer owner) {
        if (siu$preview != null) return;
        siu$preview = new SolderingPreview(menu, owner);
        menu.addSlotListener(siu$preview);
    }

    // More Red checks only currentRecipe != null on these releases.
    @ModifyReturnValue(method = "mayPickup", at = @At("RETURN"))
    private boolean siu$checkPayment(boolean allowed, Player player) {
        return allowed && (siu$preview == null || siu$preview.mayTake(player));
    }
}
