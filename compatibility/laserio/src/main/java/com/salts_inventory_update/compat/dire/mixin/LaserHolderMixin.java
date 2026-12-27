package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.laserio.common.containers.CardItemContainer;
import com.direwolf20.laserio.common.containers.LaserNodeContainer;
import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.compat.nativewindows.LaserMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Attaching a holder does not turn a node or one of its cards into a
 * different source. The holder itself has an independent inventory lock. */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.laserio.common.containers.LaserNodeContainer",
        "com.direwolf20.laserio.common.containers.CardItemContainer"
}, remap = false)
abstract class LaserHolderMixin implements DesktopNativeBlockSource {
    @Override public BlockPos desktopSourcePosition() {
        if ((Object) this instanceof LaserNodeContainer node)
            return node.tile == null ? null : node.tile.getBlockPos();
        if ((Object) this instanceof CardItemContainer card && card.direction >= 0) return card.sourceContainer;
        return null;
    }

    @Override public boolean desktopIsAuxiliaryItem(ItemStack candidate) {
        return candidate == LaserMenus.holder((AbstractContainerMenu) (Object) this);
    }
}
