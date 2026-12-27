package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.ae2.nativeview.ArmorPalette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.pedroksl.advanced_ae.client.gui.QuantumArmorStyleConfigScreen", remap = false)
abstract class ArmorStyleMixin {
    @ModifyExpressionValue(method = "init", at = @At(value = "FIELD",
            target = "Lnet/pedroksl/advanced_ae/gui/QuantumArmorStyleConfigMenu;slotIndex:I"))
    private int salts$selectedPiece(int selection) {
        return ArmorPalette.selection((AEBaseScreen<?>) (Object) this, selection);
    }
}
