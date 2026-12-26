package com.salts_inventory_update.client.automatic;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.mixin.client.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.*;
import org.joml.*;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
final class NativeFrameBuffer implements AutoCloseable {
    private GuiRenderState captured;
    private DesktopWindowBounds bounds;
    private ScreenRectangle viewport;
    private int captureOffsetX,captureOffsetY;
    void capture(DesktopRenderContext<?,?> context,AutomaticNativeWindow.State state,AutomaticNativeScope.Frame frame,DesktopWindowBounds source,int mouseX,int mouseY) {
        bounds=source;captured=new GuiRenderState();
        var graphics=new GuiGraphicsExtractor(context.minecraft(),captured,mouseX,mouseY);
        // Vanilla model/picture submissions use absolute native coordinates and do
        // not apply the graphics pose. Capture every layer in that same space,
        // then translate the complete result once when painting the window.
        captureOffsetX=frame.offsetX();captureOffsetY=frame.offsetY();
        var nativeFrame=new AutomaticNativeScope.Frame(frame.screen(),frame.owner(),frame.rendering(),
            frame.input(),frame.layout(),0,0);
        var mc=context.minecraft();var previousScreen=mc.gui.screen();
        var window = mc.getWindow();
        viewport = viewport(window.getWidth(), window.getHeight(), window.getGuiScale());
        state.capturing=true;((com.salts_inventory_update.mixin.client.NativeGuiScreenAccessor)mc.gui).salts_inventory_update$nativeScreen(state.screen);
        try { AutomaticNativeScope.call(nativeFrame,()->{state.screen.extractBackground(graphics,mouseX,mouseY,context.minecraft().getDeltaTracker().getGameTimeDeltaPartialTick(false));state.screen.extractRenderState(graphics,mouseX,mouseY,context.minecraft().getDeltaTracker().getGameTimeDeltaPartialTick(false));return null;}); }
        finally {((com.salts_inventory_update.mixin.client.NativeGuiScreenAccessor)mc.gui).salts_inventory_update$nativeScreen(previousScreen);state.capturing=false;}
    }
    void paint(GuiGraphicsExtractor graphics,DesktopWindowBounds source,int x,int y,DesktopWindowBounds parent) {
        if(captured==null)return;
        var transform=new Matrix3x2f(graphics.pose()).translate(x-source.x()+bounds.x()+captureOffsetX,y-source.y()+bounds.y()+captureOffsetY);
        var clip=new ScreenRectangle(x,y,source.width(),source.height()).transformMaxBounds(graphics.pose());
        if(parent!=null)clip=intersect(clip,new ScreenRectangle(parent.x(),parent.y(),parent.width(),parent.height()).transformMaxBounds(graphics.pose()));
        final var outputClip=intersect(clip,viewport);
        if(!visible(outputClip))return;
        var output=((AutomaticGraphicsCaptureAccessor)graphics).salts_inventory_update$renderState();
        ((AutomaticRenderStateAccessor)captured).salts_inventory_update$traverse(raw->{
            var node=(AutomaticRenderNodeAccessor)raw;
            each(node.salts_inventory_update$elementStates(),s->{var moved=new MovedElement(s,transform,outputClip);if(visible(moved.bounds())&&visible(moved.scissorArea()))output.addGuiElement(moved);});
            each(node.salts_inventory_update$glyphStates(),s->{var moved=new MovedElement(s,transform,outputClip);if(visible(moved.bounds())&&visible(moved.scissorArea()))output.addGlyphToCurrentLayer(moved);});
            each(node.salts_inventory_update$itemStates(),s->{var scissor=clip(s.scissorArea(),transform,outputClip);if(visible(scissor))output.addItem(new GuiItemRenderState(new Matrix3x2f(transform).mul(s.pose()),s.itemStackRenderState(),s.x(),s.y(),scissor));});
            each(node.salts_inventory_update$textStates(),s->{
                var a=(AutomaticTextStateAccessor)(Object)s;
                var scissor=clip(s.scissor,transform,outputClip);
                if(visible(scissor))output.addText(new GuiTextRenderState(a.salts_inventory_update$font(),a.salts_inventory_update$text(),new Matrix3x2f(transform).mul(s.pose),a.salts_inventory_update$x(),a.salts_inventory_update$y(),a.salts_inventory_update$color(),a.salts_inventory_update$backgroundColor(),a.salts_inventory_update$dropShadow(),a.salts_inventory_update$includeEmpty(),scissor));
            });
            each(node.salts_inventory_update$picturesInPictureStates(), s -> {
                if (!visible(clip(s.bounds(), transform, outputClip)) || !visible(clip(s.scissorArea(), transform, outputClip))) return;
                var picture = NativePictureStates.move(s, transform, outputClip);
                if (picture != null) output.addPicturesInPictureState(picture);
            });
            output.up();
        },GuiRenderState.TraverseRange.ALL);
    }
    private static <T> void each(List<T> values,java.util.function.Consumer<T> action){if(values!=null)values.forEach(action);}
    // Exterior rails can cross the screen edge while the native layout changes.
    // RenderPearl requires every scaled scissor to fit the physical render area,
    // including the last GUI unit when the framebuffer size is not a multiple of scale.
    static ScreenRectangle viewport(int pixelWidth, int pixelHeight, double scale) {
        return new ScreenRectangle(0, 0, (int) (pixelWidth / scale), (int) (pixelHeight / scale));
    }
    // Renderpearl rejects zero-area scissors. A fragment outside this native
    // region has nothing to submit, including deferred text and model states.
    private static boolean visible(ScreenRectangle r){return r==null||r.width()>0&&r.height()>0;}
    static ScreenRectangle intersect(ScreenRectangle a,ScreenRectangle b){if(a==null)return b;if(b==null)return a;var c=a.intersection(b);return c==null?ScreenRectangle.empty():c;}
    static ScreenRectangle clip(ScreenRectangle s,Matrix3x2fc transform,ScreenRectangle parent){return intersect(s==null?null:s.transformMaxBounds(transform),parent);}
    private record MovedElement(GuiElementRenderState source,Matrix3x2fc transform,ScreenRectangle parent) implements GuiElementRenderState {
        public com.mojang.renderpearl.api.pipeline.RenderPipeline pipeline(){return source.pipeline();}
        public net.minecraft.client.gui.render.TextureSetup textureSetup(){return source.textureSetup();}
        public ScreenRectangle scissorArea(){return clip(source.scissorArea(),transform,parent);}
        public ScreenRectangle bounds(){return clip(source.bounds(),transform,parent);}
        public void buildVertices(VertexConsumer target){source.buildVertices(new MovedVertices(target,transform));}
    }
    private record MovedVertices(VertexConsumer target,Matrix3x2fc transform) implements VertexConsumer {
        public VertexConsumer addVertex(float x,float y,float z){var p=transform.transformPosition(x,y,new Vector2f());target.addVertex(p.x,p.y,z);return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){target.setColor(r,g,b,a);return this;}
        public VertexConsumer setColor(int rgba){target.setColor(rgba);return this;}
        public VertexConsumer setUv(float u,float v){target.setUv(u,v);return this;}
        public VertexConsumer setUv1(int u,int v){target.setUv1(u,v);return this;}
        public VertexConsumer setUv2(int u,int v){target.setUv2(u,v);return this;}
        public VertexConsumer setUv3(float u,float v){target.setUv3(u,v);return this;}
        public VertexConsumer setNormal(float x,float y,float z){target.setNormal(x,y,z);return this;}
        public VertexConsumer setLineWidth(float w){target.setLineWidth(w);return this;}
    }
    public void close(){captured=null;}
}
