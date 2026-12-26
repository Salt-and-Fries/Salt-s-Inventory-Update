package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.KitchenTableSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Restore the table validity predicate missing in Cooking for Blockheads 21.11.6. */
@Pseudo
@Mixin(targets = "net.blay09.mods.cookingforblockheads.menu.KitchenMenu", remap = false)
abstract class KitchenTableMenuMixin implements KitchenTableSource {
    @Unique private BlockEntity siu$table;

    @Override public void siu$bindTable(BlockEntity table) { siu$table = table; }

    @Inject(method = {"stillValid", "method_7597"}, at = @At("RETURN"), cancellable = true, require = 1)
    private void siu$validateTable(Player player, CallbackInfoReturnable<Boolean> result) {
        var table = siu$table;
        if (table != null && result.getReturnValueZ())
            result.setReturnValue(!table.isRemoved() && table.getLevel() == player.level()
                    && player.level().isLoaded(table.getBlockPos()) && Container.stillValidBlockEntity(table, player));
    }
}
