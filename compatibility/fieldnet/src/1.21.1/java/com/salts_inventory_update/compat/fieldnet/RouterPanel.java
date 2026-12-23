package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.networking.packets.SyncChemicalListToClient;
import com.benbenlaw.routers.networking.packets.SyncFluidListToClient;
import com.benbenlaw.routers.screen.ExporterMenu;
import com.benbenlaw.routers.screen.ImporterMenu;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Only the original 1.2.0 endpoints carry lists of non-item ghost stacks. */
public final class RouterPanel extends BblWindows.Panel {
    public static void initializeClient() {
        BblWindows.initializeClient(RouterPanel::new);
    }

    private RouterPanel(String page) {
        super(page);
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        var player = context.minecraft().player;
        if (player == null || !context.visible()) return;
        var menu = context.model();
        if (channel.equals(SyncFluidListToClient.TYPE.id())) {
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), SyncFluidListToClient.STREAM_CODEC, data);
            if (menu instanceof ExporterMenu output && output.getBlockPos().equals(packet.pos()))
                output.updateFluids(packet.fluidFilters());
            if (menu instanceof ImporterMenu input && input.getBlockPos().equals(packet.pos()))
                input.updateFluids(packet.fluidFilters());
        } else if (DesktopEnvironment.isModLoaded("mekanism") && channel.equals(SyncChemicalListToClient.TYPE.id())) {
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), SyncChemicalListToClient.STREAM_CODEC, data);
            if (menu instanceof ExporterMenu output && output.getBlockPos().equals(packet.pos()))
                output.updateChemicals(packet.chemicalFilters());
            if (menu instanceof ImporterMenu input && input.getBlockPos().equals(packet.pos()))
                input.updateChemicals(packet.chemicalFilters());
        }
    }
}
