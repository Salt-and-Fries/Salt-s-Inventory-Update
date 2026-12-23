package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** A tablet opened from the offhand uses -1, the backpack sentinel. Only the
 * persistence container holds the original tablet for both hand routes. */
@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.common.container.tablet.AbstractTabletContainer", remap = false)
abstract class OccultTabletMixin implements DesktopNativeItemSource {
    @Shadow(remap = false) protected Container tabletInventory;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return (ItemStack) ForeignMenuAccess.invoke(tabletInventory, "getItemStack");
    }
}
