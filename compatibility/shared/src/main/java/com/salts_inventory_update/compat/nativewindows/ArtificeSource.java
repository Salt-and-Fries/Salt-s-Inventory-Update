package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Modifier menus open by key packet, outside the ordinary use-item call. */
public interface ArtificeSource extends DesktopNativeItemSource {
    ItemStack siu$modifierSource();

    @Override default ItemStack desktopSourceItem(ServerPlayer owner) {
        return siu$modifierSource();
    }
}
