package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import net.minecraft.world.entity.player.Player;

/** Only detached Enderthing sessions set an item lease or change visibility. */
public interface EnderKeyBinding {
    void salts$bindEnderItem(DesktopItemSources.Source source);
    void salts$setEnderViewer(Player player, boolean visible);

    /** Native interaction methods shared by physical chests and Enderthing's key adapter. */
    interface Viewer {
        void openChest(Player player);
        void closeChest(Player player);
    }
}
