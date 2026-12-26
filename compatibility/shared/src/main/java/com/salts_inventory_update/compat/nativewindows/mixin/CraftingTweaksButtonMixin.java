package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.CraftingButtons;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Retain the actual widget, selected Shift variant, sound and tooltip.
 * Its original packet would address the player's inventory menu. */
@Pseudo
@Mixin(targets = "net.blay09.mods.craftingtweaks.client.GuiTweakButton", remap = false)
abstract class CraftingTweaksButtonMixin {
    @Shadow @Final private AbstractContainerScreen<?> screen;

    @WrapOperation(method = {"onClick", "m_5716_", "method_25348", "onPress"}, require = 1, allow = 1,
            at = @At(value = "INVOKE", target = "Lnet/blay09/mods/craftingtweaks/client/GuiTweakButton;onTweakButtonClicked",
                    remap = false), remap = false)
    private void siu$table(@Coerce Object button, Player player, AbstractContainerMenu menu, @Coerce Object grid,
                           @Coerce Object tweak, Operation<Void> original) {
        if (!CraftingButtons.nativeButton(screen, tweak)) original.call(button, player, menu, grid, tweak);
    }
}
