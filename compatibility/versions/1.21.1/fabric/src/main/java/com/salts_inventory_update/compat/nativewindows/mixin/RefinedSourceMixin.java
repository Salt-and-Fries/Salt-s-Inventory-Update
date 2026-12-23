package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.api.support.slotreference.SlotReference;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Parent grids and all upgrade editors must identify the same physical item.
 * Only some editors also retain the backing stack in a field. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.AbstractBaseContainerMenu", remap = false)
abstract class RefinedSourceMixin implements DesktopNativeItemSource {
    @Shadow(remap = false) protected SlotReference disabledSlot;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return disabledSlot == null ? ItemStack.EMPTY : disabledSlot.resolve(owner).orElse(ItemStack.EMPTY);
    }
}
