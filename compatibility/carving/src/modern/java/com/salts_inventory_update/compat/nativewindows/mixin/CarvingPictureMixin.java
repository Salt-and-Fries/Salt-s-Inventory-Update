package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import com.salts_inventory_update.compat.nativewindows.CarvingPictures;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Only the output quad moves. The center is in block coordinates within the model. */
@Pseudo
@Mixin(targets = "io.github.chiselteam.chisel.client.gui.preview.PreviewPIPState", remap = false)
abstract class CarvingPictureMixin implements DesktopNativePicture<Object> {
    @Shadow @Final private BlockState blockState;
    @Shadow @Final private int[][] positions;
    @Shadow @Final private float rotX;
    @Shadow @Final private float rotY;
    @Shadow @Final private float zoom;
    @Shadow @Final private float previewScale;
    @Shadow @Final private float centerX;
    @Shadow @Final private float centerY;

    @Override public Object moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        return CarvingPictures.move(blockState, positions, rotX, rotY, zoom, previewScale,
                centerX, centerY, area, scissor);
    }
}
