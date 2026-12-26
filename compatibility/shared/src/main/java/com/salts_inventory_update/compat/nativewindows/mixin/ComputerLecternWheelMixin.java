package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** CC's lectern projects the look ray onto a zero-based terminal cell.
 * Its Lua mouse events use one-based coordinates, including the wheel. */
@Pseudo
@Mixin(targets = "dan200.computercraft.client.gui.PocketComputerLecternScreen", remap = false)
abstract class ComputerLecternWheelMixin {
    @ModifyArgs(method = {"mouseScrolled", "method_25401", "m_6050_"}, remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Ldan200/computercraft/core/input/UserComputerInput;mouseScroll(III)V"))
    private void siu$alignLecternWheel(Args event, @Local Vector2ic position) {
        // Limit this to the releases passing both raw coordinates through.
        // A publisher fix already offsetting the cell is left untouched.
        if ((int)event.get(1) == position.x() && (int)event.get(2) == position.y()) {
            event.set(1, position.x() + 1);
            event.set(2, position.y() + 1);
        }
    }
}
