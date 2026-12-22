package com.salts_inventory_update.compat.powah;

import com.mojang.blaze3d.platform.NativeImage;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.client.DesktopControlSprites;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** SIU's exact frame silhouette with the approved native gray/teal palette. */
final class PowahChrome implements AutoCloseable {
    private static final Set<PowahChrome> LIVE=Collections.newSetFromMap(new WeakHashMap<>());
    private static final Identifier CONTROLS=Identifier.fromNamespaceAndPath("salts_inventory_update","textures/gui/window_controls.png");
    private Identifier frame;
    PowahChrome(){LIVE.add(this);}
    static void reload(){for(var chrome:List.copyOf(LIVE))chrome.release();}
    private NativeImage image(String namespace,String path)throws IOException {
        try(var stream=Minecraft.getInstance().getResourceManager().getResource(Identifier.fromNamespaceAndPath(namespace,path)).orElseThrow().open()){return NativeImage.read(stream);}
    }
    private static int sample(NativeImage image, int x, int y) {
        return image.getPixel(PowahLayout.texel(x, image.getWidth()), PowahLayout.texel(y, image.getHeight()));
    }
    private int[] palette(boolean ender) throws IOException {
        if (!ender) {
            try (var blank = image("lollipop", "textures/gui/container/blank.png")) {
                return new int[]{sample(blank, 20, 20)};
            }
        }
        try (var teal = image("lollipop", "textures/gui/container/ender_blank.png");
             var widget = image("lollipop", "textures/gui/container/ender_widget.png")) {
            return new int[]{sample(widget, 0, 0), sample(teal, 19, 19), sample(teal, 20, 20),
                sample(widget, 2, 2), sample(teal, 20, 20), sample(widget, 1, 1)};
        }
    }
    private void ensure(boolean ender) {
        if(frame!=null)return;
        try(var original=image("salts_inventory_update","textures/gui/window.png")) {
            int[] levels={0,51,85,139,198,255};
            int[] colors=palette(ender);
            var result=new NativeImage(original.getWidth(),original.getHeight(),true);
            for(int y=0;y<result.getHeight();y++)for(int x=0;x<result.getWidth();x++) {
                int value=original.getPixel(x,y),light=value&255,color=value;
                if(ender) {
                    int nearest=0;
                    for(int i=1;i<levels.length;i++)if(Math.abs(light-levels[i])<Math.abs(light-levels[nearest]))nearest=i;
                    color=(value&0xff000000)|(colors[nearest]&0xffffff);
                }else if((value&0xffffff)==0xc6c6c6)color=(value&0xff000000)|(colors[0]&0xffffff);
                result.setPixel(x,y,color);
            }
            frame=Identifier.fromNamespaceAndPath("salts_inventory_compat","powah/window_"+UUID.randomUUID().toString().replace("-",""));
            Minecraft.getInstance().getTextureManager().register(frame,new DynamicTexture(()->"SIU Powah window",result));
        }catch(IOException failure){throw new IllegalStateException("Powah window palette",failure);}
    }
    void paint(DesktopRenderContext<?,?> c,List<DesktopControlState> controls,boolean ender) {
        ensure(ender);int x=c.windowX(),y=c.windowY();
        c.windowNineSlice(frame,x,y,c.windowWidth(),c.windowHeight());
        int right=controls.stream().mapToInt(s->s.bounds().x()-7).min().orElse(x+c.windowWidth()-7);
        c.text(c.trimToWidth(c.originalTitle().getString(),Math.max(0,right-x-7)),x+7,y+7,ender?0xffc2ece8:0xff303030,false);
        var window = c.windowHandle().state();
        boolean shift = c instanceof DesktopInputContext<?, ?> input && input.shiftDown();
        for (var state : controls) {
            if (state.control() == DesktopWindowControl.RESIZE_GRIP) continue;
            var b = state.bounds();
            boolean selected = switch (state.control()) {
                case PIN -> window.pinned();
                case LOCK -> window.locked();
                default -> state.selected();
            };
            if (selected != state.selected()) {
                state = new DesktopControlState(state.control(), b, state.hovered(), state.pressed(),
                    state.enabled(), selected, state.keyboardFocused());
            }
            var sprite = DesktopControlSprites.sprite(state, shift);
            c.texture(CONTROLS, b.x(), b.y(), sprite.sourceX(), sprite.sourceY(), b.width(), b.height(),
                DesktopControlSprites.SIZE, DesktopControlSprites.SIZE, 132, DesktopControlSprites.HEIGHT);
            if (state.keyboardFocused() && state.enabled()) {
                c.fill(b.x() + 2, b.y() + b.height() - 3, b.x() + b.width() - 2, b.y() + b.height() - 2,
                    ender ? 0xffc2ece8 : 0xff373737);
            }
        }
    }
    private void release(){if(frame!=null){Minecraft.getInstance().getTextureManager().release(frame);frame=null;}}
    @Override public void close(){release();LIVE.remove(this);}
}
