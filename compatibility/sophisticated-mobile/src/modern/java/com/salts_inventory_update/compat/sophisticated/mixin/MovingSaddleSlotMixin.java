package com.salts_inventory_update.compat.sophisticated.mixin;

import com.salts_inventory_update.compat.sophisticated.MovingSaddleSlot;
import java.util.List;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In Motion's required horse mixin supplies the equipment factory at default priority. */
@Mixin(value = AbstractChestedHorse.class, priority = 900, remap = false)
abstract class MovingSaddleSlotMixin {
    @Dynamic("Added by Sophisticated Storage in Motion's MixinAbstractChestedHorse")
    @Inject(method = "instantiateExtraSlots()Ljava/util/List;", at = @At("RETURN"), cancellable = true, require = 1)
    private void salts_inventory_update$useSaddleOwner(CallbackInfoReturnable<List<Slot>> result) {
        var original = result.getReturnValue();
        var repaired = MovingSaddleSlot.repair((AbstractChestedHorse) (Object) this, original);
        if (repaired != original) result.setReturnValue(repaired);
    }
}
