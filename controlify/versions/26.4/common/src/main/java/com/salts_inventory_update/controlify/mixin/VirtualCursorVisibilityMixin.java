package com.salts_inventory_update.controlify.mixin;

import com.salts_inventory_update.controlify.input.ControlifyInputBridge;
import com.salts_inventory_update.controlify.RadialInventoryScreen;
import dev.isxander.controlify.impl.screenop.ScreenRuntime;
import dev.isxander.controlify.impl.screenop.behaviours.virtualmouse.CursorRenderBehaviour;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Radial selection hides the stock cursor image while retaining Controlify's input state. */
@Mixin(CursorRenderBehaviour.class)
public abstract class VirtualCursorVisibilityMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true, remap = false)
    private void saltsControlify$hideRadialCursor(GuiGraphicsExtractor graphics, float tick, dev.isxander.controlify.api.controller.Controller controller, Runnable next, CallbackInfo callback) {
        if (ControlifyInputBridge.suppressVirtualMouseRendering()) {
            next.run();
            callback.cancel();
        }
    }

    @ModifyArgs(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;"), remap = false)
    private void saltsControlify$scaleWindowCursor(Args args) {
        if (!(Minecraft.getInstance().gui.screen() instanceof RadialInventoryScreen screen)) return;
        var mouse = ScreenRuntime.virtualMouse().orElseThrow();
        var window = Minecraft.getInstance().getWindow();
        double x = mouse.getCurrentX(0f) * (double) window.getGuiScaledWidth() / window.getScreenWidth();
        double y = mouse.getCurrentY(0f) * (double) window.getGuiScaledHeight() / window.getScreenHeight();
        float scale = screen.controllerCursorScale(x, y);
        args.set(0, (Float) args.get(0) * scale);
        args.set(1, (Float) args.get(1) * scale);
    }
}
