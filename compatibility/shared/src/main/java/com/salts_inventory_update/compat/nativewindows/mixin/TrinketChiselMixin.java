package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.TrinketItemSources;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The two Trinkets implementations both expose vanilla pickup and insertion through these slots. */
@Pseudo
@Mixin(targets = {"dev.emi.trinkets.SurvivalTrinketSlot", "eu.pb4.trinkets.impl.slots.SurvivalTrinketSlot",
        "eu.pb4.trinkets.impl.slots.StandaloneTrinketSlot"}, remap = false)
abstract class TrinketChiselMixin {
    @Inject(method = {"mayPickup", "method_7674", "mayPlace", "method_7680"}, at = @At("HEAD"),
            cancellable = true, require = 2, remap = false)
    private void siu$guardSource(CallbackInfoReturnable<Boolean> callback) {
        if (TrinketItemSources.locked((Slot) (Object) this)) callback.setReturnValue(false);
    }
}
