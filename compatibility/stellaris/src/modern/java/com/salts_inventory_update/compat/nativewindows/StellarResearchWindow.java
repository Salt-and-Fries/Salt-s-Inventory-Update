package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.exodusstudio.stellaris.common.menus.laboratory.ResearchMenu;
import org.exodusstudio.stellaris.common.network.packets.InfectionResearchResultPacket;

final class StellarResearchWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final StellarWindow DESIGN = new StellarWindow("laboratory_research", true);

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return DESIGN.title(context);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return DESIGN.nativeLayout(context);
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
            Identifier channel, byte[] data) {
        if (!InfectionResearchResultPacket.TYPE.id().equals(channel) || !(context.model() instanceof ResearchMenu menu)) return;
        var result = DesktopPayloadCodecs.decode(context.minecraft().level.registryAccess(),
                InfectionResearchResultPacket.STREAM_CODEC, data);
        menu.setResearchResult(result.success());
    }
}
