package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

/** JDT 1.6.11 consumes accepted fuel inside the handler setter. StackCopySlot caches the
 * original insertion after that call and would write it again on the next setChanged. */
public final class DireFuelSlot extends ResourceHandlerSlot {
    private final ServerPlayer player;
    private final AbstractContainerMenu menu;

    public DireFuelSlot(ServerPlayer player, AbstractContainerMenu menu, ResourceHandler<ItemResource> handler,
                        IndexModifier<ItemResource> modifier, int slot, int x, int y) {
        super(handler, modifier, slot, x, y);
        this.player = player;
        this.menu = menu;
    }

    @Override public void setByPlayer(ItemStack stack, ItemStack previous) {
        super.setByPlayer(stack, previous);
        if (DesktopSessions.activeNetworkMenu(player).orElse(null) == menu) {
            // StackCopySlot.getItem refreshes the cached copy from the handler on both
            // the minimum NeoForge release and ATM11. The former has no cache reset API.
            getItem();
        }
    }
}
