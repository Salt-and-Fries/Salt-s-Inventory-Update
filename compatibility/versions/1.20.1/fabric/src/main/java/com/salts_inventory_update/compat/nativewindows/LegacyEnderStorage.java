package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** CCL 4.4 uses its own menu factory and input type. Reuse its exact
 * codec for server and client, including the frequency owner and size. */
public final class LegacyEnderStorage {
    private LegacyEnderStorage() {}

    public static Object buffer(ByteBuf bytes) {
        try {
            return Class.forName("codechicken.lib.data.MCDataByteBuf").getConstructor(ByteBuf.class).newInstance(bytes);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing CodeChickenLib menu buffer", failure);
        }
    }

    static void installFactory() {
        var endpoint = EnderMenus.FREQUENCY;
        if (!DesktopEnvironment.isModLoaded(endpoint.mod)) return;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(endpoint.mod, () -> {
            var type = NativeMenuSupport.type(endpoint.id);
            if (type == null) return;
            DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
                var bytes = Unpooled.wrappedBuffer(data);
                try {
                    var input = Class.forName("codechicken.lib.data.MCDataInput");
                    return (AbstractContainerMenu) type.getClass().getMethod("create", int.class, Inventory.class, input)
                            .invoke(type, id, player.getInventory(), buffer(bytes));
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot reconstruct Ender Storage menu", failure);
                } finally {
                    bytes.release();
                }
            });
        }));
    }
}
