package com.salts_inventory_update.compat.enderio.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "com.enderio.base.common.capability.CoordinateSelectionHolder", remap = false)
abstract class PrintoutMixin {
    // In 6.2.18-beta the setter only writes coordinates onto already configured paper.
    // Retain the mod's own NBT writer for the first selection too.
    @ModifyExpressionValue(method = "setSelection", at = @At(value = "INVOKE",
            target = "Lcom/enderio/base/common/capability/CoordinateSelectionHolder;hasSelection()Z"), allow = 1)
    private boolean siu$allowFirstSelection(boolean present, @Coerce Object selection) {
        return present || selection != null && ModList.get().getModContainerById("enderio")
                .filter(mod -> "6.2.18-beta".equals(mod.getModInfo().getVersion().toString())).isPresent();
    }
}
