package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.core.client.gui.screen.EnderContainerScreen;
import com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigOverlay;
import com.enderio.enderio.content.filters.FilterSlot;
import com.enderio.enderio.content.machines.obelisks.ObeliskMenu;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.enderio.MachineLayer;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.enderio.core.client.gui.screen.EnderContainerScreen", remap = false)
abstract class EnderScreenMixin implements DesktopNativeSlotDecorations {
    // Ender IO draws these in its slot pass. Fluid and soul filters store a
    // resource, never an inventory stack, even when the cell contains a ghost.
    @Override public boolean desktopDecorateEmptySlot(int id) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (menu instanceof ObeliskMenu<?> obelisk)
            return id == 1 && obelisk.getBlockEntity().requiresFilter();
        var slot = menu.getSlot(id);
        return slot instanceof FilterSlot<?>;
    }

    @Shadow protected boolean shouldRenderLabels;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$trackLabels(CallbackInfo info) {
        if (((AbstractContainerScreen<?>) (Object) this).getMenu() instanceof MachineLayer host)
            host.siu$trackLabels(() -> shouldRenderLabels);
    }

    // In 1.21.1 the label pass also paints every overlay, including the I/O
    // model. Suppress only the flag guarding the two vanilla captions.
    @Redirect(method = {"renderLabels", "extractLabels"}, at = @At(value = "FIELD",
            target = "Lcom/enderio/core/client/gui/screen/EnderContainerScreen;shouldRenderLabels:Z"))
    private boolean siu$captions(EnderContainerScreen<?> screen) {
        return shouldRenderLabels && !(screen.getMenu() instanceof MachineLayer host
                && host.siu$hosted() && DesktopNativeRenderTarget.current().isPresent());
    }

    @Inject(method = "addOverlayRenderable", at = @At("RETURN"))
    private void siu$trackPanel(int layer, Renderable widget, CallbackInfoReturnable<Renderable> result) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        if (widget instanceof IOConfigOverlay io && screen.getMenu() instanceof MachineLayer host) {
            var panel = new DesktopWindowBounds(io.getX() - screen.getGuiLeft(), io.getY() - screen.getGuiTop(),
                    io.getWidth(), io.getHeight());
            host.siu$setPanel(() -> io.visible ? panel : null);
        }
    }
}
