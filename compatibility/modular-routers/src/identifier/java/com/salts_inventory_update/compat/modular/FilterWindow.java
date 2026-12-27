package com.salts_inventory_update.compat.modular;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import io.netty.buffer.Unpooled;
import me.desht.modularrouters.container.ModFilterMenu;
import me.desht.modularrouters.container.TagFilterMenu;
import me.desht.modularrouters.util.MFLocator;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

final class FilterWindow extends FilterSync {
    static void install(String name) {
        NativeWindowPolish.installTemplate("modularrouters", name, FilterWindow::new);
        if (name.equals("modularrouters:bulk_item_filter") || !RouterControls.needsInstalledList()) return;
        DesktopClientApi.onClientStarted(client -> {
            var type = NativeMenuSupport.type(name);
            if (type == null) return;
            DesktopMenuFactories.register(type, (mc, player, id, bytes) -> {
                var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(bytes), player.registryAccess());
                try {
                    var locator = MFLocator.fromNetwork(buffer);
                    // Standard openings contain only the locator. Let the publisher
                    // handle them, including hand selection and item identity.
                    if (!buffer.isReadable()) return null;
                    var source = ItemStack.STREAM_CODEC.decode(buffer);
                    if (buffer.isReadable() || locator.routerAndSlot().isEmpty())
                        throw new IllegalArgumentException("Unexpected installed filter opening");
                    var inventory = player.getInventory();
                    // The screen reads this accessor at construction for both its
                    // initial rows and the template stack sent on every edit.
                    return name.equals("modularrouters:mod_filter")
                            ? new ModFilterMenu(id, inventory, locator) {
                                @Override public ItemStack getFilterStack() { return source; }
                            }
                            : new TagFilterMenu(id, inventory, locator) {
                                @Override public ItemStack getFilterStack() { return source; }
                            };
                } finally {
                    buffer.release();
                }
            });
        });
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        Identifier channel, byte[] data) {
        if (channel.toString().equals("modularrouters:gui_sync")) receive(context, data);
    }
}
