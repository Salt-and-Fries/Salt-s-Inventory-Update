package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.Platform;
import com.refinedmods.refinedstorage.common.support.containermenu.ExtendedMenuProvider;
import com.refinedmods.refinedstorage.common.support.containermenu.NetworkNodeMenuProvider;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Follow AbstractBaseBlock's network OPEN check and ask the loader for a fresh
 * grid, watcher and opening payload. Wireless items have no placed source. */
public final class LinkedRefinedMenus {
    private LinkedRefinedMenus() {}

    public static void initialize() {
        for (String mod : java.util.List.of("refinedstorage", "cabletiers", "stepcrafter", "refinedflowanalytics",
                "refinedtypes", "extrastorage", "interdimensionalwirelesstransmitter")) {
            if (DesktopEnvironment.isModLoaded(mod)) DesktopServerApi.registerLinkedMenus(mod, LinkedRefinedMenus::open);
        }
    }

    private static boolean open(ServerPlayer player, BlockPos pos, ResourceLocation menuId) {
        var tile = player.serverLevel().getBlockEntity(pos);
        if (tile instanceof NetworkNodeMenuProvider node && !node.canOpen(player)) return true;
        if (tile instanceof ExtendedMenuProvider<?> provider) {
            Platform.INSTANCE.getMenuOpener().openMenu(player, provider);
            return true;
        }
        if (tile instanceof NetworkNodeMenuProvider provider) {
            Platform.INSTANCE.getMenuOpener().openMenu(player, provider);
            return true;
        }
        return false;
    }
}
