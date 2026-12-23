package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.block.entity.ExporterBlockEntity;
import com.benbenlaw.routers.block.entity.ImporterBlockEntity;
import com.benbenlaw.routers.block.entity.RouterBlockEntity;
import com.benbenlaw.routers.networking.packets.SyncChemicalListToClient;
import com.benbenlaw.routers.networking.packets.SyncFluidListToClient;
import com.benbenlaw.routers.screen.ExporterMenu;
import com.benbenlaw.routers.screen.ImporterMenu;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.fluids.FluidStack;

/** The publisher sends these once at open to player.containerMenu, which
 * cannot identify a detached endpoint or the current side of a combined router. */
final class RouterContents implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    @Override public boolean usesNativeOpening() { return true; }

    @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        if (context.visible()) snapshot(context);
    }

    @Override public void visibilityChanged(DesktopServerSessionContext<AbstractContainerMenu, Void> context,
                                              boolean visible) {
        if (visible) snapshot(context);
    }

    private void snapshot(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        var player = context.player();
        var menu = context.menu();
        if (!menu.stillValid(player)) return;
        if (menu instanceof ExporterMenu exporter) {
            var pos = exporter.getBlockPos();
            var block = player.level().getBlockEntity(pos);
            var source = block instanceof RouterBlockEntity router ? router.getExporter()
                    : block instanceof ExporterBlockEntity output ? output : null;
            if (source != null) send(context, pos, source.getFluidFilters(), source.getChemicalFilters());
        } else if (menu instanceof ImporterMenu importer) {
            var pos = importer.getBlockPos();
            if (player.level().getBlockEntity(pos) instanceof ImporterBlockEntity source)
                send(context, pos, source.getFluidFilters(), source.getChemicalFilters());
        }
    }

    private void send(DesktopServerSessionContext<AbstractContainerMenu, Void> context, BlockPos pos,
                      List<FluidStack> fluids, List<?> chemicals) {
        context.sendToClient(SyncFluidListToClient.TYPE.id(), new SyncFluidListToClient(pos, fluids),
                SyncFluidListToClient.STREAM_CODEC);
        if (DesktopEnvironment.isModLoaded("mekanism")) Chemicals.send(context, pos, chemicals);
    }

    private static final class Chemicals {
        private static void send(DesktopServerSessionContext<AbstractContainerMenu, Void> context, BlockPos pos,
                                 List<?> chemicals) {
            var stacks = chemicals.stream().map(mekanism.api.chemical.ChemicalStack.class::cast).toList();
            context.sendToClient(SyncChemicalListToClient.TYPE.id(), new SyncChemicalListToClient(pos, stacks),
                    SyncChemicalListToClient.STREAM_CODEC);
        }
    }
}
