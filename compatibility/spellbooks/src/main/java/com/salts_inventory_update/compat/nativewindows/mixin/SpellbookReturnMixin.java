package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.SpellStations;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Prevent an invalidated desktop alias from overwriting a newly equipped spellbook on removal. */
@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.gui.inscription_table.InscriptionTableMenu", remap = false)
abstract class SpellbookReturnMixin implements SpellStations.Book {
    @Shadow private boolean fromCurioSlot;
    @Shadow @Final private Slot spellBookSlot;
    @Unique private boolean siu$borrowedBook;

    @Override public boolean siu$borrow() {
        return siu$borrowedBook = fromCurioSlot;
    }

    @Inject(method = "lambda$removed$1", at = @At("HEAD"))
    private void siu$discardStaleAlias(Player player, Level level, BlockPos pos, CallbackInfo callback) {
        if (!siu$borrowedBook || SpellStations.matches(player, spellBookSlot)) return;
        // This is an alias to a previously equipped item, not an extra copy to return.
        fromCurioSlot = false;
        spellBookSlot.container.setItem(0, ItemStack.EMPTY);
    }
}
