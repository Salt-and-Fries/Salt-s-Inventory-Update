package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The 26.x guide covers the detached inventory and overhangs the original face. */
@Pseudo
@Mixin(targets = "com.mrbysco.forcecraft.client.screen.InfuserScreen", remap = false)
abstract class ForceInfuserGuideMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeModal, DesktopNativeSlotGeometry {
    @Shadow private boolean guideShown;
    @Shadow private Button buttonGuideLeft;
    @Shadow private Button buttonGuideRight;
    @Shadow private Button buttonGuideClose;

    protected ForceInfuserGuideMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public @Nullable DesktopWindowBounds desktopNativeModalBounds() {
        return guideShown ? new DesktopWindowBounds(-20, 20, 207, 167) : null;
    }

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        var bounds = desktopNativeModalBounds();
        return bounds == null ? List.of() : List.of(new DesktopNativeView.Widget(
                "forcecraft/guide", "editor", Component.empty(), bounds, true, true));
    }

    @Override public @Nullable DesktopWindowBounds desktopSlotBounds(int menuSlotId, DesktopWindowBounds original) {
        return guideShown ? null : original;
    }

    @Override public int desktopSlotAt(double x, double y) {
        if (guideShown) return -1;
        for (var child : children()) if (child.isMouseOver(x + leftPos, y + topPos)) return -1;
        for (var slot : menu.slots)
            if (slot.isActive() && x >= slot.x - 1 && x < slot.x + 17
                    && y >= slot.y - 1 && y < slot.y + 17) return slot.index;
        return -1;
    }

    // Keep the original entry-selection code. Only the guide controls may
    // receive the subsequent click, never a slot or the infuse button below.
    @Inject(method = "mouseClicked", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"),
            cancellable = true)
    private void siu$guideClick(MouseButtonEvent event, boolean twice, CallbackInfoReturnable<Boolean> result) {
        if (!guideShown || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        if (!buttonGuideClose.mouseClicked(event, twice) && !buttonGuideLeft.mouseClicked(event, twice))
            buttonGuideRight.mouseClicked(event, twice);
        result.setReturnValue(true);
    }
}
