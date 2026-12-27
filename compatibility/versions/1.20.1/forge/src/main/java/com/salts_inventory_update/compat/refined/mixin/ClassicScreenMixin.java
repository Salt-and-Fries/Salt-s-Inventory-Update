package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.RSKeyBindings;
import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.refinedmods.refinedstorage.container.slot.filter.FilterSlot;
import com.refinedmods.refinedstorage.container.slot.filter.FluidFilterSlot;
import com.refinedmods.refinedstorage.screen.BaseScreen;
import com.refinedmods.refinedstorage.screen.grid.GridScreen;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.refined.ClassicClient;
import com.salts_inventory_update.compat.refined.ClassicView;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.screen.BaseScreen", remap = false)
abstract class ClassicScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> implements DesktopNativeWidgetInput {
    protected ClassicScreenMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    // Every visible grid ticks. Only the keyboard owner may clear its matrix.
    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true, remap = false)
    private static void siu$gridClear(net.minecraft.client.KeyMapping binding, CallbackInfoReturnable<Boolean> result) {
        if (binding == RSKeyBindings.CLEAR_GRID_CRAFTING_MATRIX
                && DesktopClientApi.currentNativeMenu() instanceof GridContainerMenu
                && !(net.minecraft.client.Minecraft.getInstance().screen instanceof GridScreen)) {
            result.setReturnValue(false);
        }
    }

    // Filter amounts and Ctrl alternatives start in BaseScreen.slotClicked,
    // before vanilla pickup. Keep drag, quick clear and ordinary cells on
    // the desktop path. Cable Tiers injects its own amount page here too.
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if (button > 1 || hasShiftDown() || !context.carriedStack().isEmpty()) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        for (var widget : context.nativeView().widgets())
            if (widget.visible() && widget.active() && DesktopNativeRegion.contains(widget.bounds(), point.x(), point.y()))
                return false;
        for (var cell : context.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y()))
                continue;
            var slot = menu.getSlot(cell.menuSlotId());
            if (slot instanceof FilterSlot item && item.isSizeAllowed() && item.hasItem()
                    || slot instanceof FluidFilterSlot fluid && fluid.isSizeAllowed()
                    && !fluid.getFluidInventory().getFluid(fluid.getSlotIndex()).isEmpty()) {
                slotClicked(slot, slot.index, button, ClickType.PICKUP);
                return true;
            }
        }
        return false;
    }

    @Inject(method = "runActions()V", at = @At("HEAD"), remap = false)
    private void siu$attach(CallbackInfo ci) {
        var screen = (BaseScreen<?>) (Object) this;
        if (screen.getMenu() instanceof ClassicView owner) owner.siu$classicScreen(screen);
    }

    // RS normally queues callbacks by screen class. Two open grids of the
    // same class must never claim one another's snapshots.
    @Inject(method = "executeLater(Ljava/lang/Class;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static <T> void siu$run(Class<T> type, Consumer<T> action, CallbackInfo ci) {
        if (ClassicClient.apply(type, action)) ci.cancel();
    }
}
