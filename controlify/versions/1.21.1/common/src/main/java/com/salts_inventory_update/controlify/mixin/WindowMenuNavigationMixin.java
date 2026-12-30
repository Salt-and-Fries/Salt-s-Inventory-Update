package com.salts_inventory_update.controlify.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceHost;
import com.salts_inventory_update.controlify.WorkspacePlatform;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ScreenProcessor;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep a desktop menu navigable through a gamepad handoff. No virtual click may hit a slot below it. */
@Mixin(value = ScreenProcessor.class, remap = false)
public abstract class WindowMenuNavigationMixin {
    @Shadow @Final public Screen screen;

    @Inject(method = "onControllerUpdate", at = @At("HEAD"), cancellable = true)
    private void saltsControlify$navigateMenu(ControllerEntity controller, CallbackInfo callback) {
        if (screen != WorkspacePlatform.screen() || !(screen instanceof DesktopWorkspaceHost.LocalNavigation menu)
                || !menu.ownsWindowNavigation()) return;
        callback.cancel();
        var input = controller.input().orElse(null);
        if (input == null) return;
        var current = input.stateNow();
        var previous = input.stateThen();
        float threshold = WorkspacePlatform.threshold(input);
        // Read the configured inputs even when the virtual mouse owns the active binding context.
        int key = GLFW.GLFW_KEY_UNKNOWN;
        for (var binding : java.util.List.of(ControlifyBindings.GUI_BACK, ControlifyBindings.GUI_NAVI_LEFT,
                ControlifyBindings.GUI_NAVI_RIGHT, ControlifyBindings.GUI_NAVI_UP, ControlifyBindings.GUI_NAVI_DOWN,
                ControlifyBindings.VMOUSE_SNAP_LEFT, ControlifyBindings.VMOUSE_SNAP_RIGHT,
                ControlifyBindings.VMOUSE_SNAP_UP, ControlifyBindings.VMOUSE_SNAP_DOWN, ControlifyBindings.GUI_PRESS)) {
            var button = binding.on(controller).boundInput();
            if (button.state(current) <= threshold || button.state(previous) > threshold) continue;
            if (binding == ControlifyBindings.GUI_BACK) key = GLFW.GLFW_KEY_ESCAPE;
            else if (binding == ControlifyBindings.GUI_PRESS) key = GLFW.GLFW_KEY_ENTER;
            else if (binding == ControlifyBindings.GUI_NAVI_LEFT || binding == ControlifyBindings.GUI_NAVI_UP
                    || binding == ControlifyBindings.VMOUSE_SNAP_LEFT || binding == ControlifyBindings.VMOUSE_SNAP_UP)
                key = GLFW.GLFW_KEY_LEFT;
            else key = GLFW.GLFW_KEY_RIGHT;
            break;
        }
        if (key != GLFW.GLFW_KEY_UNKNOWN) screen.keyPressed(key, 0, 0);
    }
}
