package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.core.client.gui.widgets.BaseEnumPickerWidget;
import com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigOverlay;
import com.enderio.enderio.content.filters.fluid.FluidFilterSlot;
import com.enderio.enderio.content.filters.soul.SoulFilterSlot;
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
        return slot instanceof FluidFilterSlot || slot instanceof SoulFilterSlot;
    }

    @Shadow protected boolean shouldRenderLabels;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$trackLabels(CallbackInfo info) {
        if (((AbstractContainerScreen<?>) (Object) this).getMenu() instanceof MachineLayer host)
            host.siu$trackLabels(() -> shouldRenderLabels);
    }

    // The desktop owns the two captions. Leave machine-specific readouts in subclasses.
    @Inject(method = {"renderLabels", "extractLabels"}, at = @At("HEAD"), cancellable = true)
    private void siu$captions(CallbackInfo info) {
        if (shouldRenderLabels && ((AbstractContainerScreen<?>) (Object) this).getMenu() instanceof MachineLayer host
                && host.siu$hosted() && DesktopNativeRenderTarget.current().isPresent()) info.cancel();
    }

    // 26.1.2's container scroll handler can stop before forwarding to the hovered enum picker.
    // Let the actual widget perform the action within the original desktop input scope.
    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void siu$picker(double x, double y, double dx, double dy, CallbackInfoReturnable<Boolean> result) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        if (!(screen.getMenu() instanceof MachineLayer host) || !host.siu$hosted()) return;
        var panel = host.siu$panelBounds();
        if (panel != null && x >= screen.getGuiLeft() + panel.x() && x < screen.getGuiLeft() + panel.x() + panel.width()
                && y >= screen.getGuiTop() + panel.y() && y < screen.getGuiTop() + panel.y() + panel.height()) return;
        for (var child : screen.children()) {
            if (child instanceof BaseEnumPickerWidget<?> picker && picker.isActive() && picker.isMouseOver(x, y)
                    && picker.mouseScrolled(x, y, dx, dy)) {
                result.setReturnValue(true);
                return;
            }
        }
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
