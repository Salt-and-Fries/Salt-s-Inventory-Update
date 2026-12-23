package com.salts_inventory_update.compat.pneumatic;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.SessionFragments;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import io.netty.buffer.Unpooled;
import me.desht.pneumaticcraft.common.inventory.AbstractPneumaticCraftMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class PneumaticWindows implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private final String name;
    private final SessionFragments stream = new SessionFragments();

    private PneumaticWindows(String name) { this.name = name; }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> PneumaticMenus.install());
        for (String name : PneumaticMachines.TYPES)
            NativeWindowPolish.installTemplate(PneumaticMenus.MOD, PneumaticMenus.MOD + ":" + name,
                    () -> new PneumaticWindows(name));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return PneumaticLayout.compose(name, context.nativeView());
    }

    @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int index) {
        return name.equals("charging_station") && index >= 5 && index <= 9;
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        if (!channel.equals(PneumaticWire.UPDATE) || !(context.model() instanceof AbstractPneumaticCraftMenu<?> menu)
                || menu.containerId != context.sessionId() || context.minecraft().player == null) return;
        byte[] payload = stream.receive(data);
        if (payload == null) return;
        var bytes = PneumaticWire.buffer(Unpooled.wrappedBuffer(payload), context.minecraft().player);
        try {
            while (bytes.isReadable()) PneumaticWire.read(bytes, menu);
        } finally {
            bytes.release();
        }
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        PneumaticBoard.opened(context.model(), context.minecraft().player);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        PneumaticBoard.closed(context.model());
        stream.clear();
    }
}
