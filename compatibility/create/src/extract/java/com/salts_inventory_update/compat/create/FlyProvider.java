package com.salts_inventory_update.compat.create;

import com.zurrtum.create.foundation.gui.menu.MenuBase;
import com.zurrtum.create.foundation.gui.menu.MenuProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;

final class FlyProvider {
    private FlyProvider() {}

    static Component title(MenuProvider provider) {
        return provider.getDisplayName();
    }

    static MenuBase<?> create(MenuProvider provider, int id, Inventory inventory,
                              ServerPlayer player, RegistryFriendlyByteBuf data) {
        // The 26.x helper enters the port's per-player packet context.
        return MenuProvider.createMenu(provider, id, inventory, player, data);
    }
}
