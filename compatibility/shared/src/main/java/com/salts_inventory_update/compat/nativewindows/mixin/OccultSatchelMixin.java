package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The opening slot can be ambiguous for offhand and equipped satchels. The menu's
 * own persistence container always has the exact physical source on the server. */
@Pseudo
@Mixin(targets = {"com.klikli_dev.occultism.common.container.storage.SatchelContainer",
    "com.klikli_dev.occultism.common.container.satchel.AbstractSatchelContainer"}, remap = false)
abstract class OccultSatchelMixin implements DesktopNativeItemSource {
    @Shadow(remap = false) protected Container satchelInventory;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return (ItemStack) ForeignMenuAccess.invoke(satchelInventory, "getItemStack");
    }
}
