package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.salts_inventory_update.compat.ae2.nativeview.AEWindow;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** WTLib 26 resolves this button to a global hotkey. ExtendedAE and WTLib
 * share one hotkey for two different cards. Keep the clicked definition
 * while we have it, and leave all non-desktop hotkeys alone. */
@Pseudo
@Mixin(targets = "de.mari_023.ae2wtlib.api.gui.TerminalSelectionPanel", remap = false)
public abstract class TerminalSelectionPanelMixin {
    @Shadow @Final private static int BUTTON_WIDTH;
    @Shadow public abstract Rect2i getBounds();
    @Unique private AEBaseScreen<?> salts$owner;
    @Unique private int salts$dx;
    @Unique private int salts$dy;

    @Inject(method = "populateScreen", at = @At("HEAD"), remap = false)
    private void salts$bind(Consumer<AbstractWidget> add, Rect2i bounds, AEBaseScreen<?> screen, CallbackInfo ci) {
        salts$owner = screen.isDesktopHosted() ? screen : null;
        salts$dx = salts$dy = 0;
    }

    // The native backing is open on its right, against the lower inventory
    // frame. With that frame removed, wrap the whole composite by one native
    // toolbar column. The same origin drives paint, tooltip and pick bounds.
    @Inject(method = "updateBeforeRender", at = @At("HEAD"), remap = false)
    private void salts$wrap(CallbackInfo ci) {
        if (salts$owner == null) return;
        salts$dx = salts$dy = 0;
        var panel = getBounds();
        var body = salts$owner.desktopContentBounds();
        int step = BUTTON_WIDTH + 2;
        if (panel.getY() + panel.getHeight() + 3 > body.getY() + body.getHeight()
                && panel.getX() - step >= 3) {
            salts$dx = -step;
            salts$dy = body.getY() + 3 - panel.getY();
        }
    }

    @ModifyReturnValue(method = "x", at = @At("RETURN"), remap = false)
    private int salts$column(int x) { return x + salts$dx; }

    @ModifyReturnValue(method = "y", at = @At("RETURN"), remap = false)
    private int salts$row(int y) { return y + salts$dy; }

    @Inject(method = "lambda$new$0", at = @At("HEAD"), cancellable = true, remap = false)
    private static void salts$selectTerminal(@Coerce Object definition, Button button, CallbackInfo ci) {
        if (AEWindow.routeTerminalChoice(definition)) ci.cancel();
    }
}
