package com.salts_inventory_update.compat.oritech.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import rearth.oritech.client.ui.render.BlockPreviewRenderState;

@Pseudo
@Mixin(targets = "rearth.oritech.client.ui.render.BlockPreviewRenderState", remap = false)
abstract class BlockPreviewPictureMixin implements DesktopNativePicture<BlockPreviewRenderState> {
    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        return raw.transformMaxBounds(((BlockPreviewRenderState) (Object) this).pose());
    }

    @Override public BlockPreviewRenderState moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var source = (BlockPreviewRenderState) (Object) this;
        return new BlockPreviewRenderState(source.blocks(), source.rotationX(), source.rotationY(),
                source.centerX(), source.centerY(), source.centerZ(), source.partialTick(), source.cacheTexture(),
                area.left(), area.top(), area.right(), area.bottom(), source.scale(), new Matrix3x2f(), scissor)
                .withEffects(source.effects());
    }
}
