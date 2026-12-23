package com.salts_inventory_update.compat.cyclops;

import java.util.function.Predicate;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.integratedterminals.core.client.gui.CraftingJobGuiData;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalCraftingJobs;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalCraftingJobsPlan;
import org.cyclops.integratedterminals.network.packet.CancelCraftingJobPacket;
import org.cyclops.integratedterminals.network.packet.OpenCraftingJobsGuiPacket;
import org.cyclops.integratedterminals.network.packet.OpenCraftingJobsPlanGuiPacket;

/** Match the publisher's canonical message for this exact terminal and job.
 * The client's packet cannot choose a different cable face or arbitrary job. */
final class TerminalJobs {
    private TerminalJobs() {}

    static boolean detail(AbstractContainerMenu menu, Predicate<OpenCraftingJobsPlanGuiPacket> matches) {
        if (!(menu instanceof ContainerTerminalCraftingJobs jobs)) return false;
        var target = jobs.getTarget().orElse(null);
        if (target == null) return false;
        var part = target.getCenter();
        for (var entry : jobs.getCraftingJobs()) {
            var data = new CraftingJobGuiData(part.getPos().getBlockPos(), part.getSide(),
                    jobs.getChannel(), entry.getHandler(), entry.getCraftingPlanFlat().getId());
            if (matches.test(new OpenCraftingJobsPlanGuiPacket(data))) return true;
        }
        return false;
    }

    static boolean overview(AbstractContainerMenu menu, Predicate<OpenCraftingJobsGuiPacket> matches) {
        if (!(menu instanceof ContainerTerminalCraftingJobsPlan plan)) return false;
        var data = plan.getCraftingJobGuiData();
        return matches.test(new OpenCraftingJobsGuiPacket(data.getPos(), data.getSide()));
    }

    static boolean cancel(AbstractContainerMenu menu, Predicate<CancelCraftingJobPacket> matches) {
        return menu instanceof ContainerTerminalCraftingJobsPlan plan
                && matches.test(new CancelCraftingJobPacket(plan.getCraftingJobGuiData()));
    }
}
