package com.salts_inventory_update.compat.sophisticated.client;

import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;

/** Native child construction reads the parent's live inventory handler through player.containerMenu. */
public final class BackpackMenus {
    private BackpackMenus() {}

    public static void register(MenuType<?> type, DesktopMenuFactories.Factory factory) {
        DesktopMenuFactories.registerTransition(type, (minecraft, player, id, data, previous) -> {
            if (!(previous instanceof BackpackContainer || previous instanceof BackpackSettingsContainerMenu)) {
                return factory.create(minecraft, player, id, data);
            }
            var saved = player.containerMenu;
            player.containerMenu = previous;
            try {
                return factory.create(minecraft, player, id, data);
            } finally {
                player.containerMenu = saved;
            }
        });
    }
}
