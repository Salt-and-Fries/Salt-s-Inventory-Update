package com.salts_inventory_update.compat.security.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.geforcemods.securitycraft.screen.components.GuiBlockModelRenderState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Keep the publisher's block model and live rotation in the selector's projected bounds. */
@Pseudo
@Mixin(targets = "net.geforcemods.securitycraft.screen.components.GuiBlockModelRenderState", remap = false)
abstract class DevicePreviewMixin implements DesktopNativePicture<GuiBlockModelRenderState> {
    @Override public GuiBlockModelRenderState moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var source = (GuiBlockModelRenderState) (Object) this;
        return new GuiBlockModelRenderState(source.blockState(), source.be(), source.beRenderer(), source.blockAndTintGetter(),
                source.rotation(), area.left(), area.top(), area.right(), area.bottom(), source.scale(), scissor);
    }
}
