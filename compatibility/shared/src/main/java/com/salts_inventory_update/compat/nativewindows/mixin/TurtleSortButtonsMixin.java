package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** ReFoxed normally puts the player controls just right of the ninth column.
 * A live CC turtle has another four columns there. */
@Pseudo
@Mixin(targets = "invtweaks.events.ClientEvents", remap = false)
abstract class TurtleSortButtonsMixin {
    @ModifyExpressionValue(method = "onScreenEventInit", remap = false, at = {
            @At(value = "FIELD", target = "Lnet/minecraft/world/inventory/Slot;x:I"),
            @At(value = "FIELD", target = "Lnet/minecraft/world/inventory/Slot;f_40220_:I")
    })
    private static int siu$turtlePlayerAnchor(int x, @Local AbstractContainerScreen<?> view) {
        if (!view.getClass().getName().equals("dan200.computercraft.client.gui.TurtleScreen")) return x;
        var slots = view.getMenu().slots;
        if (slots.size() != 54 || x != slots.get(24).x) return x;
        int offset = 17, width = 14, border = 8;
        if (x + offset + width <= slots.get(0).x) return x;
        // The 17-pixel sidebar is empty alongside the player rows.
        // Keep the original listeners and hitboxes together under the power controls.
        return slots.get(16).x - border - width - offset;
    }
}
