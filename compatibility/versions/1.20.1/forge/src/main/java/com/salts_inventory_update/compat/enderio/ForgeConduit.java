package com.salts_inventory_update.compat.enderio;

import com.enderio.conduits.common.conduit.connection.DynamicConnectionState;
import com.enderio.conduits.common.init.EIOConduitTypes;
import com.enderio.conduits.common.menu.ConduitMenu;
import com.enderio.conduits.common.menu.ConduitSlot;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.nio.ByteBuffer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** 6.x stores the selected type on the menu, but the connection settings on the world block. */
public final class ForgeConduit {
    public static final ResourceLocation SELECT = ResourceIds.of("salts_inventory_compat", "enderio/conduit_tab");

    private ForgeConduit() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        NativeMenuSupport.bindNative(type, true);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerNativePayload(type, SELECT, (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (!context.visible() || !(context.menu() instanceof ConduitMenu menu)
                    || !context.menu().stillValid(context.player())) return;
            byte[] data = context.data();
            if (data.length != Integer.BYTES) {
                context.reject("Invalid conduit selection");
                return;
            }
            // Never interpret an old tab index against a rearranged or replaced bundle.
            int selected = ByteBuffer.wrap(data).getInt();
            var bundle = menu.getBlockEntity().getBundle();
            for (var candidate : bundle.getTypes()) {
                if (EIOConduitTypes.getConduitId(candidate) == selected
                        && bundle.getConnectionState(menu.getDirection(), candidate) instanceof DynamicConnectionState) {
                    menu.setConduitType(candidate);
                    menu.getConduitSlots().forEach(ConduitSlot::updateVisibilityPosition);
                    context.broadcastChanges();
                    return;
                }
            }
            context.reject("Conduit no longer connected on this face");
        });
    }

    static int tabs(AbstractContainerMenu model) {
        var menu = (ConduitMenu) model;
        var bundle = menu.getBlockEntity().getBundle();
        int count = 0;
        for (var type : bundle.getTypes())
            if (bundle.getConnectionState(menu.getDirection(), type) instanceof DynamicConnectionState) count++;
        return count;
    }
}
