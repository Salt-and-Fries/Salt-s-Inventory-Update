package com.salts_inventory_update.client.automatic;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.*;
/** Rebuild concrete vanilla picture states so the native renderer still recognizes their type. */
final class NativePictureStates {
    private NativePictureStates(){}
    static @org.jspecify.annotations.Nullable PictureInPictureRenderState move(PictureInPictureRenderState source,Matrix3x2fc transform,ScreenRectangle clip) {
        if (source instanceof com.salts_inventory_update.api.client.desktop.DesktopNativePicture<?> adapter) {
            var target = NativePicturePlacement.place(adapter, source.x0(), source.y0(), source.x1(), source.y1(),
                source.scissorArea(), transform, clip);
            if (target == null) return null;
            var moved = (PictureInPictureRenderState) target.move(adapter);
            target.validate(moved.x0(), moved.y0(), moved.x1(), moved.y1(), moved.scissorArea());
            return moved;
        }
        if(source instanceof net.minecraft.client.renderer.state.gui.pip.GuiBannerResultRenderState s)return new net.minecraft.client.renderer.state.gui.pip.GuiBannerResultRenderState(s.flag(),s.baseColor(),s.resultBannerPatterns(),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).y),java.lang.Math.round(transform.transformPosition(s.x1(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y1(),new Vector2f()).y),NativeFrameBuffer.clip(s.scissorArea(),transform,clip),NativeFrameBuffer.clip(s.bounds(),transform,clip));
        if(source instanceof net.minecraft.client.renderer.state.gui.pip.GuiProfilerChartRenderState s)return new net.minecraft.client.renderer.state.gui.pip.GuiProfilerChartRenderState(new Matrix3x2f(transform).mul(s.pose()),s.chartData(),s.x0(),s.y0(),s.x1(),s.y1(),NativeFrameBuffer.clip(s.scissorArea(),transform,clip),NativeFrameBuffer.clip(s.bounds(),transform,clip));
        if(source instanceof net.minecraft.client.renderer.state.gui.pip.GuiBookModelRenderState s)return new net.minecraft.client.renderer.state.gui.pip.GuiBookModelRenderState(s.bookModel(),s.texture(),s.open(),s.flip(),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).y),java.lang.Math.round(transform.transformPosition(s.x1(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y1(),new Vector2f()).y),s.scale()*(float)java.lang.Math.hypot(transform.m00(),transform.m01()),NativeFrameBuffer.clip(s.scissorArea(),transform,clip),NativeFrameBuffer.clip(s.bounds(),transform,clip));
        if(source instanceof net.minecraft.client.renderer.state.gui.pip.OversizedItemRenderState s)return new net.minecraft.client.renderer.state.gui.pip.OversizedItemRenderState(s.guiItemRenderState(),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).y),java.lang.Math.round(transform.transformPosition(s.x1(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y1(),new Vector2f()).y));
        if(source instanceof net.minecraft.client.renderer.state.gui.pip.GuiSkinRenderState s)return new net.minecraft.client.renderer.state.gui.pip.GuiSkinRenderState(s.playerModel(),s.texture(),s.rotationX(),s.rotationY(),s.pivotY(),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).y),java.lang.Math.round(transform.transformPosition(s.x1(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y1(),new Vector2f()).y),s.scale()*(float)java.lang.Math.hypot(transform.m00(),transform.m01()),NativeFrameBuffer.clip(s.scissorArea(),transform,clip),NativeFrameBuffer.clip(s.bounds(),transform,clip));
        if(source instanceof net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState s)return new net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState(s.renderState(),s.translation(),s.rotation(),s.overrideCameraAngle(),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y0(),new Vector2f()).y),java.lang.Math.round(transform.transformPosition(s.x1(),s.y0(),new Vector2f()).x),java.lang.Math.round(transform.transformPosition(s.x0(),s.y1(),new Vector2f()).y),s.scale()*(float)java.lang.Math.hypot(transform.m00(),transform.m01()),NativeFrameBuffer.clip(s.scissorArea(),transform,clip),NativeFrameBuffer.clip(s.bounds(),transform,clip));
        throw new IllegalArgumentException("Unsupported custom native picture state: "+source.getClass().getName());
    }
}
