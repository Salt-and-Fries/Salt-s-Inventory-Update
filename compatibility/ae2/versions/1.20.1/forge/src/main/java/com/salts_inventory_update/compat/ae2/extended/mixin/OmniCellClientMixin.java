package com.salts_inventory_update.compat.ae2.extended.mixin;

import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import com.salts_inventory_update.compat.ae2.menu.DesktopMenuConstructionScope;
import com.salts_inventory_update.compat.ae2.nativeview.PortableCellClientView;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** AE2 15 requires a cell even on the client. Omni Cells stores its contents in server data. */
@Pseudo
@Mixin(targets = "com.wintercogs.ae2omnicells.common.me.AEUniversalCellHandler", remap = false)
public abstract class OmniCellClientMixin {
    @Inject(method = "getCellInventory", at = @At("RETURN"), cancellable = true, remap = false)
    private void siu$portableView(ItemStack stack, ISaveProvider provider, CallbackInfoReturnable<StorageCell> result) {
        if (result.getReturnValue() != null || provider != null || !EffectiveSide.get().isClient()
                || !DesktopMenuConstructionScope.detached() || !stack.getItem().getClass().getName()
                        .equals("com.wintercogs.ae2omnicells.common.items.AEPortableUniversalCellItem")) return;
        result.setReturnValue(PortableCellClientView.INSTANCE);
    }
}
