package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.OrderedFrames;
import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;

final class CyclopsWindow extends CompactNativeTemplate<OrderedFrames> {
    CyclopsWindow(Function<DesktopNativeView, DesktopNativeLayout> layout) {
        super(layout);
    }

    @Override public OrderedFrames createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new OrderedFrames();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context,
                                        ResourceLocation channel, byte[] data) {
        if (!(context.model() instanceof ContainerExtended menu)) return;
        if (!channel.equals(ValueNotifyPacket.TYPE.id())) {
            CyclopsUpdates.receive(menu, context.minecraft().player, context.state(), channel.toString(), data);
            return;
        }
        var fields = (ValueFields) DesktopPayloadCodecs.decode(context.minecraft().level.registryAccess(),
                ValueNotifyPacket.CODEC, data);
        menu.onUpdate(fields.siu$valueId(), fields.siu$value());
    }
}
