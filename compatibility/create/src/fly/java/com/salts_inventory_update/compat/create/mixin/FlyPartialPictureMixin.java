package com.salts_inventory_update.compat.create.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import com.salts_inventory_update.compat.create.FlyPartial;
import com.zurrtum.create.client.catnip.gui.render.PartialRenderState;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.zurrtum.create.client.catnip.gui.render.PartialRenderState", remap = false)
abstract class FlyPartialPictureMixin implements DesktopNativePicture<Object>, FlyPartial {
    @Shadow private BiConsumer<PoseStack, Float> transform;
    @Shadow private float partialTicks;
    @Unique private PartialRenderState siu$source;

    @Override public Object siu$textureOwner() { return siu$source == null ? this : siu$source; }

    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        return raw.transformMaxBounds(((PartialRenderState) (Object) this).pose);
    }

    @Override public Object moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var source = (PartialRenderState) (Object) this;
        var copy = new PartialRenderState();
        copy.model = source.model;
        copy.dirty = source.dirty;
        copy.padding = source.padding;
        copy.size = source.size;
        copy.pose = new Matrix3x2f();
        copy.bounds = scissor;
        copy.scissor = scissor;
        copy.x1 = area.left();
        copy.y1 = area.top();
        copy.x2 = area.right();
        copy.y2 = area.bottom();
        var state = (FlyPartialPictureMixin) (Object) copy;
        state.transform = transform;
        state.partialTicks = partialTicks;
        state.siu$source = source;
        return copy;
    }

    @Inject(method = "clearDirty", at = @At("TAIL"))
    private void siu$prepared(CallbackInfo callback) {
        if (siu$source != null) siu$source.clearDirty();
    }
}
