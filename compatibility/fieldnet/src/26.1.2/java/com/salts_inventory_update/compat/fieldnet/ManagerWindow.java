package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.manager.ManagerSnapshot;
import com.benbenlaw.routers.screen.RouterManagerScreen;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.OrderedFrames;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import io.netty.buffer.Unpooled;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The chart sizes itself from the viewport. Keep its native graph, hints, node count and key. */
public final class ManagerWindow extends CompactNativeTemplate<OrderedFrames> {
    public ManagerWindow() {
        super(view -> DesktopNativeLayout.builder().keep("machine", view.imageBounds(), 0, 0).build());
    }

    public static void initializeClient() {
        NativeWindowPolish.installTemplate("routers", BblMenus.id("router_manager"), ManagerWindow::new);
    }

    @Override public OrderedFrames createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new OrderedFrames();
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context) {
        return Component.translatable("gui.routers.manager.title");
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context,
                                        Identifier channel, byte[] data) {
        if (!ManagerSnapshot.TYPE.id().equals(channel)) return;
        var frame = context.state().accept(data);
        if (frame == null || !context.visible() || !(context instanceof DesktopNativeContext<?, ?> host)) return;
        host.runNativeAction(screen -> {
            if (!(screen instanceof RouterManagerScreen manager) || manager.getMenu() != context.model()) return;
            var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(frame), context.minecraft().player.registryAccess());
            try {
                var snapshot = ManagerSnapshot.STREAM_CODEC.decode(buffer);
                if (buffer.isReadable()) throw new IllegalArgumentException("Trailing BBL snapshot bytes");
                manager.setSnapshot(snapshot);
            } finally {
                buffer.release();
            }
        });
    }
}
