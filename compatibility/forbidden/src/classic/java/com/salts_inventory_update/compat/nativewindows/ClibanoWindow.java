package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ResiduesStorage;
import com.stal111.forbidden_arcanus.common.inventory.clibano.ClibanoMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class ClibanoWindow extends ForbiddenClient.Panel {
    ClibanoWindow() {
        super(new DesktopWindowBounds(0, 14, 176, 65));
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        if (!channel.equals(ForbiddenVersion.RESIDUES) || !(context.model() instanceof ClibanoMenu menu)) return;
        var level = context.minecraft().level;
        if (level != null) menu.setResidueData(DesktopPayloadCodecs.decode(level.registryAccess(),
                ResiduesStorage.STREAM_CODEC, data).getResidueTypeAmountMap());
    }
}
