package com.salts_inventory_update.compat.ae2.server;

import appeng.api.implementations.menuobjects.ItemMenuHost;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.curios.CuriosEquipment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** AE2 19 and 26 can open a portable menu from the player's inventory or a Curios locator. */
final class AeItemSources {
    private AeItemSources() {}

    static void register(MenuType<?> type) {
        DesktopItemSources.register(type, (player, menu) -> {
            var host = host(player, menu);
            return host == null ? null
                    : PortableItemSource.resolve(player, host.getPlayerInventorySlot(), host.getItemStack());
        });
        if (DesktopEnvironment.isModLoaded("curios")) {
            DesktopExternalItemSources.register(type, (player, menu) -> {
                if (!(player instanceof ServerPlayer)) return null;
                var host = host(player, menu);
                if (host == null || host.getPlayerInventorySlot() != null) return null;
                // Re-reading AE2's locator after a swap would select the new stack.
                // Reserve the original object so an identical replacement closes the session.
                return CuriosEquipment.acquireIfEquipped(player, host.getItemStack());
            });
        }
    }

    private static ItemMenuHost<?> host(Player player, AbstractContainerMenu menu) {
        if (!(menu instanceof AEBaseMenu ae)) return null;
        // A card editor targets the card configuration. The terminal that
        // owns it is still mutable and must stay locked for the whole edit.
        Object target = ae.getTarget();
        if (!(target instanceof ItemMenuHost<?>) && ae instanceof appeng.menu.ISubMenu sub)
            target = sub.getHost();
        return target instanceof ItemMenuHost<?> item && item.getPlayer() == player ? item : null;
    }
}
