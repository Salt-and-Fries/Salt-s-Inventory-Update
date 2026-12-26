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
        // The port's interface is independent of vanilla's Nameable interface.
        // Loom may keep the intermediary name of its only title getter.
        for (var method : MenuProvider.class.getMethods()) {
            if (method.getReturnType() == Component.class && method.getParameterCount() == 0) {
                try {
                    return (Component) method.invoke(provider);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot read Create Fly title", failure);
                }
            }
        }
        throw new IllegalStateException("No Create Fly title getter");
    }

    static MenuBase<?> create(MenuProvider provider, int id, Inventory inventory,
                              ServerPlayer player, RegistryFriendlyByteBuf data) {
        return provider.createMenu(id, inventory, player, data);
    }
}
