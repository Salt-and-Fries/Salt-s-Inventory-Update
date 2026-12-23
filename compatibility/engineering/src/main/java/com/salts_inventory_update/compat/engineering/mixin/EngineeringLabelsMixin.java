package com.salts_inventory_update.compat.engineering.mixin;

import blusunrize.immersiveengineering.client.gui.AutoWorkbenchScreen;
import blusunrize.immersiveengineering.client.gui.MixerScreen;
import blusunrize.immersiveengineering.client.gui.ToolboxScreen;
import blusunrize.immersiveengineering.client.gui.TurretScreen;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.client.gui.IEContainerScreen", remap = false)
abstract class EngineeringLabelsMixin {
    // The title sits on the toolbox lid and the player label touches the
    // turret's Add button and the final mixer and workbench cell borders.
    // SIU supplies both labels outside the art.
    @Inject(method = {"renderLabels", "m_280003_"}, at = @At("HEAD"), cancellable = true)
    private void siu$labels(CallbackInfo ci) {
        if (((Object) this instanceof ToolboxScreen || (Object) this instanceof TurretScreen<?>
                || (Object) this instanceof MixerScreen || (Object) this instanceof AutoWorkbenchScreen)
                && DesktopNativeRenderTarget.current().isPresent()) ci.cancel();
    }
}
