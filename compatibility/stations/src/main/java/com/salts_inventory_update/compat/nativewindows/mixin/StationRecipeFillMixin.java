package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.StationTarget;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep upstream recipe planning and max-fill calculation, change only the hosted transport. */
@Pseudo
@Mixin(targets = "com.breakinblocks.justenoughcraftingtables.integration.RecipeFill", remap = false)
abstract class StationRecipeFillMixin {
    @Inject(method = "send", at = @At("HEAD"), cancellable = true, remap = false)
    private static void salts$sendFill(@Coerce Object menu, List<ItemStack> templates, int sets, CallbackInfo ci) {
        if (!(menu instanceof StationTarget target) || target.siu$stationInput() == null) return;
        target.siu$stationFill(templates, sets);
        ci.cancel();
    }
}
