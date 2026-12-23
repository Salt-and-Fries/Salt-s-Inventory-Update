package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The native method resolves hotbar, offhand, inventory and equipped remote indices. */
@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.common.container.storage.StorageRemoteContainer", remap = false)
abstract class OccultRemoteMixin implements DesktopNativeItemSource {
    @Shadow(remap = false) public abstract ItemStack getStorageRemote();

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return getStorageRemote();
    }
}
