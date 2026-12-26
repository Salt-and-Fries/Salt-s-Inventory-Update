package com.salts_inventory_update.compat.create.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import com.zurrtum.create.client.catnip.gui.render.BlockTransformRenderState;
import com.zurrtum.create.client.catnip.gui.render.ItemTransformRenderState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Apply the original GUI pose once. The transform key already carries the model rotation. */
@Pseudo
@Mixin(targets = {
        "com.zurrtum.create.client.catnip.gui.render.ItemTransformRenderState",
        "com.zurrtum.create.client.catnip.gui.render.BlockTransformRenderState"
}, remap = false)
abstract class FlyTransformPictureMixin implements DesktopNativePicture<Object> {
    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        Object picture = this;
        return raw.transformMaxBounds(picture instanceof ItemTransformRenderState item
                ? item.pose() : ((BlockTransformRenderState) picture).pose());
    }

    @Override public Object moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        Object picture = this;
        if (picture instanceof ItemTransformRenderState item)
            return new ItemTransformRenderState(item.key(), new Matrix3x2f(), scissor,
                    area.left(), area.top(), area.right(), area.bottom(), scissor);
        return new BlockTransformRenderState(((BlockTransformRenderState) picture).key(), new Matrix3x2f(),
                scissor, area.left(), area.top(), area.right(), area.bottom(), scissor);
    }
}
