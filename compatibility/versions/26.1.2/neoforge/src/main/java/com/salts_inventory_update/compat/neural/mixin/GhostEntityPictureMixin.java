package com.salts_inventory_update.compat.neural.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import dev.shadowsoffire.hostilenetworks.client.ghost.GhostEntityRenderState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Preserve the original ghost, pose and spin when its plate moves to the desktop edge. */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.client.ghost.GhostEntityRenderState", remap = false)
abstract class GhostEntityPictureMixin implements DesktopNativePicture<GhostEntityRenderState> {
    @Override public GhostEntityRenderState moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var state = (GhostEntityRenderState) (Object) this;
        return new GhostEntityRenderState(state.renderState(), state.translation(), state.rotation(),
                state.overrideCameraAngle(), state.entityOffset(), state.alpha(), area.left(), area.top(),
                area.right(), area.bottom(), state.scale(), scissor);
    }
}
