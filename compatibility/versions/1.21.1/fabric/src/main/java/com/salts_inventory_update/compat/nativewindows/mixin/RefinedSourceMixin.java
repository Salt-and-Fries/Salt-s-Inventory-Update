package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.api.support.slotreference.SlotReference;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.refined.RefinedSources;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Parent grids and all upgrade editors must identify the same physical item.
 * Only some editors also retain the backing stack in a field. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.AbstractBaseContainerMenu", remap = false)
abstract class RefinedSourceMixin implements DesktopNativeItemSource, RefinedSources.Owner {
    @Shadow(remap = false) protected SlotReference disabledSlot;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        var reference = disabledSlot != null ? disabledSlot : (SlotReference) RefinedSources.monitorSlot(this, owner, "slotReference");
        return reference == null ? ItemStack.EMPTY : reference.resolve(owner).orElse(ItemStack.EMPTY);
    }

    @Override public DesktopExternalItemSources.Lease siu$equipment(Player owner) {
        var reference = disabledSlot != null ? disabledSlot : (SlotReference) RefinedSources.monitorSlot(this, owner, "slotReference");
        return reference instanceof RefinedSources.Equipped curio
                ? RefinedSources.acquire(owner, curio, () -> reference.resolve(owner).orElse(ItemStack.EMPTY)) : null;
    }
}
