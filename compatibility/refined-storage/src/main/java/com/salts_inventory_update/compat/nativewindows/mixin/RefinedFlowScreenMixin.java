package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.refined.RefinedFlowSession;
import com.ultramega.refinedflowanalytics.network.MenuStateUpdateMessage;
import com.ultramega.refinedflowanalytics.screen.FlowGridScreen;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The publisher normally finds its active graph through Minecraft.screen.
 * Bind the specific graph that requested the data, including after resize. */
@Pseudo
@Mixin(targets = "com.ultramega.refinedflowanalytics.screen.FlowGridScreen", remap = false)
abstract class RefinedFlowScreenMixin implements RefinedFlowSession.Receiver {
    @Shadow private boolean showingDetails;

    @Override public boolean siu$flowDetails() { return showingDetails; }

    @Override public void siu$flowUpdate(MenuStateUpdateMessage packet) {
        ((FlowGridScreen) (Object) this).updateMenuState(packet.requestId(), packet.state());
    }

    @WrapMethod(method = "requestCurrentGenerationStats", remap = false)
    private void siu$bindGraph(Operation<Void> original) {
        var screen = (FlowGridScreen) (Object) this;
        var menu = screen.getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) {
            original.call();
            return;
        }
        ((RefinedFlowSession) (Object) menu).siu$attachFlow(this);
        // The original request tracker only starts a generation when it sees
        // the exact active menu. Send via the owning desktop at its next tick.
        var previous = menu.entity.containerMenu;
        menu.entity.containerMenu = menu;
        try {
            original.call();
        } finally {
            menu.entity.containerMenu = previous;
        }
    }
}
