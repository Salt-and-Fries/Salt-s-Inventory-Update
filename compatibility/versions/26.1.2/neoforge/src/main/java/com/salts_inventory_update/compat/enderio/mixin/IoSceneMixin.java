package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigSceneRenderState;
import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigSceneRenderState", remap = false)
abstract class IoSceneMixin implements DesktopNativePicture<IOConfigSceneRenderState> {
    @Override public IOConfigSceneRenderState moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var state = (IOConfigSceneRenderState) (Object) this;
        return new IOConfigSceneRenderState(area.left(), area.right(), area.top(), area.bottom(), state.scale(),
                scissor, area.intersection(scissor), state.viewMatrix(), state.primaryBlocks(), state.neighborBlocks(),
                state.selection());
    }
}
