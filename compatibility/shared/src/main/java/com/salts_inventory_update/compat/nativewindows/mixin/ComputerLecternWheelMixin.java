package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** CC's lectern projects the look ray onto a zero-based terminal cell.
 * Its Lua mouse events use one-based coordinates, including the wheel. */
@Pseudo
@Mixin(targets = "dan200.computercraft.client.gui.PocketComputerLecternScreen", remap = false)
abstract class ComputerLecternWheelMixin {
    // Change each argument only if it still equals the raw hit. A publisher
    // fix already offsetting either coordinate is left untouched.
    @ModifyArg(method = {"mouseScrolled", "method_25401", "m_6050_"}, index = 1, remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Ldan200/computercraft/core/input/UserComputerInput;mouseScroll(III)V"))
    private int siu$lecternWheelColumn(int column, @Local Vector2ic position) {
        return column == position.x() ? column + 1 : column;
    }

    @ModifyArg(method = {"mouseScrolled", "method_25401", "m_6050_"}, index = 2, remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Ldan200/computercraft/core/input/UserComputerInput;mouseScroll(III)V"))
    private int siu$lecternWheelRow(int row, @Local Vector2ic position) {
        return row == position.y() ? row + 1 : row;
    }
}
