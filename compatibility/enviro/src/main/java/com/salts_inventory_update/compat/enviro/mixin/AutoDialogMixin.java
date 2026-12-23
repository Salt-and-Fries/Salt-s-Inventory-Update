package com.salts_inventory_update.compat.enviro.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import com.valoryk.vlib.core.ui.client.VLContainerScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.valoryk.vlib.multiblock.ui.client.ControllerAutoGui", remap = false)
abstract class AutoDialogMixin implements DesktopNativeDialog {
    @Shadow protected VLContainerScreen<?> backGui;

    @Override public Screen desktopNativeParent(Screen inputOwner) {
        return backGui == inputOwner ? inputOwner : null;
    }
}
