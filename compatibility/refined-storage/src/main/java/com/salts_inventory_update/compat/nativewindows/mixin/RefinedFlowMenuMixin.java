package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.compat.refined.RefinedFlowSession;
import com.ultramega.refinedflowanalytics.network.MenuState;
import com.ultramega.refinedflowanalytics.network.MenuStateUpdateMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Flow asks for an initial snapshot inside init(), before a native window has
 * an input context. Flush the latest requested view on its own authenticated
 * tick. Flow's request ID rejects old answers after a filter or detail change. */
@Pseudo
@Mixin(targets = "com.ultramega.refinedflowanalytics.container.FlowGridContainerMenu", remap = false)
abstract class RefinedFlowMenuMixin implements RefinedFlowSession {
    @Unique private RefinedFlowSession.Receiver siu$receiver;
    @Unique private MenuStateUpdateMessage siu$pending;

    @Inject(method = "sendMenuStateUpdate", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$queueRequest(Player player, long request, MenuState state, CallbackInfo ci) {
        var menu = (AbstractContainerMenu) (Object) this;
        if (player instanceof ServerPlayer || siu$receiver == null) return;
        siu$pending = new MenuStateUpdateMessage(menu.containerId, request, state);
        ci.cancel();
    }

    @Override public void siu$attachFlow(RefinedFlowSession.Receiver receiver) {
        siu$receiver = receiver;
    }

    @Override public boolean siu$showingFlowDetails() {
        return siu$receiver != null && siu$receiver.siu$flowDetails();
    }

    @Override public void siu$receiveFlow(MenuStateUpdateMessage packet) {
        if (siu$receiver != null) siu$receiver.siu$flowUpdate(packet);
    }

    @Override public void siu$flushFlow(DesktopInputContext<?, ?> context) {
        if (siu$pending != null && context.sendPayload(MenuStateUpdateMessage.TYPE.id(), siu$pending,
                MenuStateUpdateMessage.STREAM_CODEC)) siu$pending = null;
    }
}
