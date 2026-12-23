package com.salts_inventory_update.compat.modular.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.desht.modularrouters.client.gui.IMouseOverHelpProvider;
import me.desht.modularrouters.client.gui.MouseOverHelp;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Modular Routers 26.2.0.1 targets an early NeoForge beta. Register its one
 * help listener on the current event without asking the bus to reflect the
 * obsolete ContainerScreenEvent.Render.Foreground descriptor. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.ModularRoutersClient", remap = false)
abstract class RouterEventsMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/bus/api/IEventBus;register(Ljava/lang/Object;)V", remap = false))
    private void siu$registerHelp(IEventBus bus, Object listener, Operation<Void> register) {
        if (listener != MouseOverHelp.class) {
            register.call(bus, listener);
            return;
        }
        bus.addListener(ScreenEvent.Render.Foreground.class, event -> {
            if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                    || !(screen instanceof IMouseOverHelpProvider provider)) return;
            var gui = event.getGuiGraphics();
            gui.pose().pushMatrix();
            try {
                // The old event ran in container-relative coordinates.
                gui.pose().translate(screen.getLeftPos(), screen.getTopPos());
                ((RouterHelpAccess) provider.getMouseOverHelp()).siu$drawHelp(gui, event.getMouseX(), event.getMouseY());
            } finally {
                gui.pose().popMatrix();
            }
        });
    }
}
