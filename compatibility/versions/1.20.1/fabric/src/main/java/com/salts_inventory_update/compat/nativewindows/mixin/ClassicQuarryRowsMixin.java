package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.GameRegistries;
import com.salts_inventory_update.compat.ResourceIds;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** On 1201.1.136 saving the initial filter creates an item list without an expansion tag.
 * CompoundTag.getInt then returns zero and the next close erases the saved items. */
@Pseudo
@Mixin(targets = "com.yogpc.qp.machines.module.FilterModuleItem", remap = false)
abstract class ClassicQuarryRowsMixin {
    @Inject(method = "getRowsFromStack", at = @At("RETURN"), cancellable = true, require = 1, remap = false)
    private static void siu$defaultRows(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        if (result.getReturnValueI() != 0) return;
        var tag = stack.getTag();
        if (tag != null && !tag.contains("filter_items_rows")
                && ResourceIds.of("quarryplus", "filter_module").equals(GameRegistries.ITEM.getKey(stack.getItem())))
            result.setReturnValue(2);
    }
}
