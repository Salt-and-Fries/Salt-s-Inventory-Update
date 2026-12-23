package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;

final class CyclopsWindow extends CompactNativeTemplate<Void> {
    CyclopsWindow(Function<DesktopNativeView, DesktopNativeLayout> layout) {
        super(layout);
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        if (!channel.equals(ValueNotifyPacket.TYPE.id()) || !(context.model() instanceof ContainerExtended menu)) return;
        var fields = (ValueFields) DesktopPayloadCodecs.decode(context.minecraft().level.registryAccess(),
                ValueNotifyPacket.CODEC, data);
        menu.onUpdate(fields.siu$valueId(), fields.siu$value());
    }
}
