package com.salts_inventory_update.client.automatic;

import java.util.*;
import java.util.function.Supplier;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.desktop.widget.DesktopWidgets;
import com.salts_inventory_update.api.client.input.*;
import com.salts_inventory_update.debug.DesktopDebug;
import com.salts_inventory_update.mixin.client.AutomaticContainerScreenAccessor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Opt-in wrapper: ordinary API definitions and unconfigured automatic windows never enter this renderer. */
@SuppressWarnings({"rawtypes","unchecked"})
public final class NativeTemplateWindow extends AutomaticNativeWindow {
    final DesktopNativeTemplate template;
    final State initial;
    Object consumerState;
    DesktopNativeView view;
    DesktopNativeLayout plan;
    private int ownerLayoutHash;
    private int popupCount;
    private Map<String, DesktopWindowExtension.Fold> folded = Map.of();
    int scrollX,scrollY;
    boolean failed;
    String layoutError="";
    DesktopNativeLayout.Point pointerSource;
    private static final int THUMB_SIZE = 12;
    private record ScrollCapture(boolean vertical, DesktopWidgets.ScrollbarDrag drag) {
        // Keep ownership of the matching release even if the track vanished during a drag.
        static final ScrollCapture INERT = new ScrollCapture(false, null);
    }
    private ScrollCapture hostScroll;
    boolean capturedBehindFrame;
    public boolean inspecting;
    final NativeWindowInspector inspector = new NativeWindowInspector(this);

    @Override protected boolean usesAutomaticBars() { return false; }

    public NativeTemplateWindow(State state,DesktopNativeTemplate template) { super(state);initial=state;this.template=template;view=snapshot(state); }
    public void enableInspector(){inspector.start();}
    private DesktopNativeView snapshot(State s) {
        var a=(AutomaticContainerScreenAccessor)s.screen;
        var panels=template!=null && s.screen instanceof DesktopNativeSlotGeometry geometry
                ? geometry.prepareDesktopPanels() : List.<DesktopNativeView.Widget>of();
        var slots=new ArrayList<DesktopNativeView.Slot>();
        for(int i=0;i<s.screen.getMenu().slots.size();i++){
            var slot=s.screen.getMenu().getSlot(i);
            boolean player=com.salts_inventory_update.api.desktop.DesktopMenuBindings.isPlayerInventorySlot(
                    s.screen.getMenu(),slot,com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(net.minecraft.client.Minecraft.getInstance().player));
            slots.add(NativeSlotSnapshot.capture(i,slot,player,
                    s.screen instanceof DesktopNativeSlotGeometry geometry ? geometry : null,template));
        }
        var widgets=new ArrayList<DesktopNativeView.Widget>();int index=0;
        for(var child:s.screen.children())if(child instanceof AbstractWidget w){
            if(w.getWidth()>0&&w.getHeight()>0)widgets.add(new DesktopNativeView.Widget("widget/"+index,w.getClass().getName(),w.getMessage(),new DesktopWindowBounds(
                w.getX()-a.salts_inventory_update$nativeLeft(),w.getY()-a.salts_inventory_update$nativeTop(),w.getWidth(),w.getHeight()),w.visible,w.active));index++;
        }
        widgets.addAll(panels);
        var l=s.layout;
        return new DesktopNativeView(s.screen.getClass().getName(),new DesktopWindowBounds(0,0,Math.max(1,a.salts_inventory_update$nativeWidth()),Math.max(1,a.salts_inventory_update$nativeHeight())),
            new DesktopWindowBounds(l.x(),l.y(),l.width(),l.height()),slots,widgets);
    }
    private <C> C extension(DesktopWindowContext<?,?> c) { return NativeTemplateContexts.view(c,consumerState,view,(x,y)->sourceAt(c,x,y)); }
    private <R> R call(Supplier<R> callback,R fallback) {
        if(template==null||failed)return fallback;
        try{return callback.get();}catch(RuntimeException failure){failed=true;DesktopDebug.warn("native template callback failed screen={} reason={}",view.screenType(),failure.toString());return fallback;}
    }
    private boolean retained(DesktopWindowContext<?,?> c,DesktopNativeView.Slot slot) {
        return !slot.player()||call(()->template.retainPlayerSlot(extension(c),slot.menuSlotId()),false);
    }
    private void run(Runnable callback){call(()->{callback.run();return true;},false);}
    @Override public State createState(DesktopWindowSetupContext<AbstractContainerMenu> c) {
        State s=super.createState(c);if(template!=null)consumerState=call(()->template.createState(c),null);return s;
    }
    @Override public void prepareLayout(DesktopWindowContext<AbstractContainerMenu,State> c) {
        super.prepareLayout(c);view=snapshot(c.state());
        run(()->template.prepareLayout(extension(c)));
        try {
            DesktopNativeLayout next=inspector.override(view);
            if(next==null)next=call(()->template.nativeLayout(extension(c)),null);
            if(next==null)next=DesktopNativeLayout.automatic(view.automaticBounds());
            plan=Objects.requireNonNull(next,"native layout");
            ownerLayoutHash = plan.hashCode();
            popupCount = 0;
            if (template != null && !inspecting && c.state().screen instanceof DesktopNativeSlotGeometry geometry) {
                var panels = geometry.desktopPopupRegions(c, plan);
                if (!panels.isEmpty()) {
                    var combined = plan.toBuilder();
                    for (var panel : panels) {
                        if (!panel.exterior()) throw new IllegalArgumentException("Native popup must be exterior");
                        combined.region(panel);
                    }
                    plan = combined.build();
                    popupCount = panels.size();
                }
            }
            for(var slot:view.slots())if(retained(c,slot)&&slot.active())for(var region:plan.regions())
                if(!region.covers(slot.bounds())&&region.pieces().stream().anyMatch(piece->DesktopNativeRegion.intersects(piece,slot.bounds())))
                    throw new IllegalArgumentException("Region "+region.id()+" partially clips real slot "+slot.menuSlotId()+"; include or hide the complete cell");
            layoutError="";
        } catch(RuntimeException failure) {
            if(!layoutError.equals(failure.toString()))DesktopDebug.warn("native template layout declined: {}",failure.toString());
            layoutError=failure.toString();plan=DesktopNativeLayout.automatic(view.automaticBounds());
            ownerLayoutHash = plan.hashCode();
            popupCount = 0;
        }
        folded = foldedControls(c);
        var viewport=viewport(c);
        clampScroll(viewport);
        if (hostScroll != null && hostScroll.drag() != null
                && (!validTrack(c, viewport) || NativeModalLayer.bounds(c.state().screen) != null)) {
            hostScroll = ScrollCapture.INERT;
        }
        if (c.state().screen.getFocused() instanceof AbstractWidget widget && !canFocus(c, viewport, widget))
            c.state().screen.setFocused(null);
    }
    /** Resolve once per layout so the original native capture, gesture coordinates and placement never move. */
    private Map<String, DesktopWindowExtension.Fold> foldedControls(DesktopWindowContext<AbstractContainerMenu, State> c) {
        if (!c.extensionsRetracted() || template == null || inspecting || c.surface().mode() != DesktopSurfaceMode.SALT
                || NativeModalLayer.bounds(c.state().screen) != null) return Map.of();
        var regions = plan.regions();
        Map<String, DesktopWindowExtension> result = null;
        DesktopNativeContext context = null;
        List<DesktopWindowRegion> custom = List.of();
        for (int i = 0; i < regions.size() - popupCount; i++) {
            var r = regions.get(i);
            if (!r.exterior()) continue;
            int width = r.source().width(), height = r.source().height();
            var edge = DesktopWindowExtension.supportingEdge(c.windowWidth(), c.windowHeight(), r.x(), r.y(), width, height);
            if (edge == null) continue;
            if (context == null) {
                context = extension(c);
                if (template instanceof DesktopWindowPresentation presentation) {
                    custom = call(() -> presentation.externalRegions(extension(c)), List.of());
                }
            }
            // An independent drawing callback can add a surround to a captured tray.
            // Leave composite parts together unless their owner moves them as a unit.
            if (custom.stream().anyMatch(b -> b.visual() && b.x() < r.x() + width && b.x() + b.width() > r.x()
                    && b.y() < r.y() + height && b.y() + b.height() > r.y())) continue;
            var owner = context;
            if (!call(() -> template.canRetractNativeRegion(owner, r), false)) continue;
            if (result == null) result = new HashMap<>();
            result.put(r.id(), new DesktopWindowExtension(edge, new DesktopWindowBounds(r.x(), r.y(), width, height), true));
        }
        return result == null ? Map.of() : DesktopWindowExtension.layout(c, result);
    }

    DesktopNativeLayout layout() { return plan==null?DesktopNativeLayout.automatic(view.automaticBounds()):plan; }
    private NativeTemplateViewport viewport(DesktopWindowContext<?,?> c) {
        var l=layout();return NativeTemplateViewport.resolve(l.width(),l.height(),c.contentWidth(),c.contentHeight(),l.scrollable());
    }
    private DesktopWindowSize size(DesktopWindowContext<?,?> c) {
        var l=layout();var inset=c.surface().insets();
        int width=l.width(),height=l.height();
        if(l.scrollable()){
            int top=0,bottom=0,left=0,right=0;
            for(var r:externalRegions(c))if(r.constrainsWindow()){
                top=Math.max(top,-r.y());left=Math.max(left,-r.x());
                bottom=Math.max(bottom,r.y()+r.height()-c.windowHeight());right=Math.max(right,r.x()+r.width()-c.windowWidth());
            }
            int[] fit=NativeTemplateViewport.fit(width,height,c.environment().viewportWidth()-inset.horizontal()-left-right,
                c.environment().viewportHeight()-inset.vertical()-top-bottom);
            width=fit[0];height=fit[1];
        }
        return inset.surfaceSize(width,height);
    }
    @Override public DesktopWindowSize minSize(DesktopWindowContext<AbstractContainerMenu,State> c){return size(c);}
    @Override public DesktopWindowSize maxSize(DesktopWindowContext<AbstractContainerMenu,State> c){return size(c);}
    @Override public DesktopWindowSize desiredWindowSize(DesktopWindowContext<?,?> c){return size(c);}
    @Override public String layoutRevision(DesktopWindowContext<AbstractContainerMenu,State> c){return "native-template-1:"+ownerLayoutHash+":"+inspecting+":"+call(()->template.layoutRevision(extension(c)),"");}
    @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu,State> c){return call(()->template.surface(extension(c)),DesktopWindowSurface.SALT);}
    @Override public void tick(DesktopWindowContext<AbstractContainerMenu,State> c){super.tick(c);run(()->template.tick(extension(c)));}
    @Override public void opened(DesktopWindowContext<AbstractContainerMenu,State> c){run(()->template.opened(extension(c)));}
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu,State> c){try{if(template!=null)template.closed(extension(c));}finally{super.closed(c);}}
    @Override public void moved(DesktopWindowContext<AbstractContainerMenu,State> c){run(()->template.moved(extension(c)));}
    @Override public void resized(DesktopWindowContext<AbstractContainerMenu,State> c){run(()->template.resized(extension(c)));}
    @Override public void loadLocalState(DesktopWindowContext<AbstractContainerMenu,State> c,CompoundTag tag){run(()->template.loadLocalState(extension(c),tag));}
    @Override public void saveLocalState(DesktopWindowContext<AbstractContainerMenu,State> c,CompoundTag tag){run(()->template.saveLocalState(extension(c),tag));}
    @Override public Component title(DesktopWindowContext<AbstractContainerMenu,State> c){return call(()->template.title(extension(c)),c.originalTitle());}
    @Override public DesktopWindowOptions options(DesktopWindowContext<AbstractContainerMenu,State> c){return call(()->template.options(extension(c)),DesktopWindowOptions.DEFAULT);}
    @Override public boolean modal(DesktopWindowContext<AbstractContainerMenu,State> c){return NativeModalLayer.bounds(c.state().screen)!=null||call(()->template.modal(extension(c)),false);}
    @Override public DesktopWindowDecoration decoration(DesktopWindowContext<AbstractContainerMenu,State> c){
        DesktopWindowDecoration renderer=call(()->template.decoration(extension(c)),null);
        if(renderer==null)return null;
        return new DesktopWindowDecoration<AbstractContainerMenu,State>() {
            @Override public DesktopChromeMetrics metrics(){return renderer.metrics();}
            @Override public void render(DesktopRenderContext<AbstractContainerMenu,State> draw,List<DesktopControlState> controls){
                run(()->renderer.render(extension(draw),controls));
            }
        };
    }
    @Override public DesktopWindowAttachment attachment(DesktopWindowContext<AbstractContainerMenu,State> c){return call(()->template.attachment(extension(c)),null);}
    @Override public List<DesktopPopup> popups(DesktopWindowContext<AbstractContainerMenu,State> c){return call(()->template.popups(extension(c)),List.of());}
    @Override public boolean dismissPopup(DesktopWindowContext<AbstractContainerMenu,State> c,String id,DesktopPopup.Dismissal why){return call(()->template.dismissPopup(extension(c),id,why),false);}
    @Override public List<DesktopSurfaceControl> managementControls(DesktopWindowContext<AbstractContainerMenu,State> c){return call(()->template.managementControls(extension(c)),List.of());}
    @Override public void renderManagementControls(DesktopRenderContext<AbstractContainerMenu,State> c,List<DesktopControlState> controls){run(()->template.renderManagementControls(extension(c),controls));}
    @Override public void renderOverlay(DesktopRenderContext<AbstractContainerMenu,State> c){
        run(()->template.renderOverlay(extension(c)));
        if (popupCount > 0) paintFragments(c, true, true);
        if(inspecting)inspector.render(c);
    }
    @Override public List<DesktopWindowRegion> externalRegions(DesktopWindowContext<?,?> c){
        var list=new ArrayList<DesktopWindowRegion>();
        var regions = layout().regions();
        for (int i = 0; i < regions.size(); i++) {
            var r = regions.get(i);
            if (!r.exterior()) continue;
            var tab = folded.get(r.id());
            if (tab != null) tab.addRim(list);
            for (var piece : r.pieces()) {
                int x = r.x() + piece.x() - r.source().x(), y = r.y() + piece.y() - r.source().y();
                var region = r.interactive() ? DesktopWindowRegion.visualAndInteractive(x, y, piece.width(), piece.height())
                        : DesktopWindowRegion.visual(x, y, piece.width(), piece.height());
                if (i >= regions.size() - popupCount) {
                    region = region.transientRegion();
                    if (r.interactive()) region = region.withRole(DesktopHitRole.POPUP);
                }
                list.add(tab == null ? region : DesktopWindowExtension.placementOnly(region));
            }
        }
        if(template instanceof DesktopWindowPresentation p)list.addAll(call(()->p.externalRegions(extension(c)),List.of()));
        if(inspecting)list.addAll(inspector.regions(c));return List.copyOf(list);
    }
    @Override public void renderBehindFrame(DesktopRenderContext<?,?> c){
        if(layout().regions().stream().anyMatch(DesktopNativeRegion::exterior)){
            capture((DesktopRenderContext)c);capturedBehindFrame=true;paintFragments((DesktopRenderContext)c,true,false);
        }
        if(template instanceof DesktopWindowPresentation p)run(()->p.renderBehindFrame(extension(c)));
    }
    @Override public void updateTooltipState(DesktopWindowContext<?,?> c,int x,int y,boolean active){if(template instanceof DesktopWindowPresentation p)run(()->p.updateTooltipState(extension(c),x,y,active));}
    @Override public void environmentChanged(DesktopWindowContext<AbstractContainerMenu,State> c,DesktopWindowEnvironment environment){run(()->template.environmentChanged(extension(c),environment));}
    @Override public void windowStateChanged(DesktopWindowContext<AbstractContainerMenu,State> c,DesktopWindowState state){run(()->template.windowStateChanged(extension(c),state));}
    @Override public void gestureChanged(DesktopWindowContext<AbstractContainerMenu,State> c,DesktopGestureEvent event){run(()->template.gestureChanged(extension(c),event));}
    @Override public void focusChanged(DesktopWindowContext<AbstractContainerMenu,State> c,boolean focused){run(()->template.focusChanged(extension(c),focused));}
    @Override public void keyboardFocusChanged(DesktopWindowContext<AbstractContainerMenu,State> c,boolean focused){super.keyboardFocusChanged(c,focused);run(()->template.keyboardFocusChanged(extension(c),focused));}
    private boolean canFocus(DesktopWindowContext<?, State> c, NativeTemplateViewport vp, AbstractWidget widget) {
        if (!widget.visible || !widget.active || widget.getWidth() <= 0 || widget.getHeight() <= 0) return false;
        var a = (AutomaticContainerScreenAccessor)c.state().screen;
        var bounds = new DesktopWindowBounds(widget.getX() - a.salts_inventory_update$nativeLeft(),
                widget.getY() - a.salts_inventory_update$nativeTop(), widget.getWidth(), widget.getHeight());
        for (var placement : layout().placements(bounds))
            if (visibleBounds(c, vp, placement) != null) return true;
        return false;
    }
    @Override public boolean focusNext(DesktopWindowContext<AbstractContainerMenu,State> c,boolean forward){
        if(NativeModalLayer.bounds(c.state().screen)!=null||call(()->template.focusNext(extension(c),forward),false))return true;
        var screen = c.state().screen;
        var vp = viewport(c);
        var children = screen.children();
        int current = children.indexOf(screen.getFocused());
        if (current < 0 && !forward) current = children.size();
        for (int step = 1; step <= children.size(); step++) {
            int index = Math.floorMod(current + (forward ? step : -step), children.size());
            if (children.get(index) instanceof AbstractWidget widget && canFocus(c, vp, widget)) {
                screen.setFocused(widget);
                return true;
            }
        }
        return false;
    }
    @Override public void narrate(DesktopWindowContext<AbstractContainerMenu,State> c,net.minecraft.client.gui.narration.NarrationElementOutput output){if(template==null)super.narrate(c,output);else run(()->template.narrate(extension(c),output));}
    @Override public void cancelPointer(DesktopWindowContext<?,?> c){super.cancelPointer(c);pointerSource=null;hostScroll=null;inspector.cancel();if(template instanceof DesktopWindowPresentation p)run(()->p.cancelPointer(extension(c)));}
    private AutomaticNativeScope.Frame inputFrame(DesktopWindowContext<?,State> c,DesktopInputContext<?,?> input) {
        var a=(AutomaticContainerScreenAccessor)c.state().screen;var l=c.state().layout;
        return new AutomaticNativeScope.Frame(c.state().screen,c.state(),null,input,l,0,0);
    }
    public boolean hasNativePanels() { return popupCount > 0; }

    public boolean nativePopupAt(double windowX, double windowY) {
        if (popupCount == 0) return false;
        var regions = layout().regions();
        for (int i = regions.size() - 1; i >= regions.size() - popupCount; i--) {
            var r = regions.get(i);
            if (r.interactive() && r.contains(windowX - r.x() + r.source().x(), windowY - r.y() + r.source().y())) return true;
        }
        return false;
    }
    Optional<DesktopNativeLayout.Point> sourceAt(DesktopWindowContext<?,?> c,double x,double y) {
        var point = unmaskedSourceAt(c,x,y);
        if (point.isEmpty() || !(c.state() instanceof State state)) return point;
        var overlay = NativeModalLayer.bounds(state.screen);
        return overlay == null || DesktopNativeRegion.contains(overlay,point.get().x(),point.get().y())
            ? point : Optional.empty();
    }
    private Optional<DesktopNativeLayout.Point> unmaskedSourceAt(DesktopWindowContext<?,?> c,double x,double y) {
        var external=layout().exteriorSourceAt(x-c.windowX(),y-c.windowY());
        if (external.isPresent() && !folded.containsKey(external.get().regionId())) return external;
        var vp=viewport(c);
        if(x<c.contentX()||y<c.contentY()||x>=c.contentX()+vp.width()||y>=c.contentY()+vp.height())return Optional.empty();
        return layout().sourceAt(x-c.contentX()+scrollX,y-c.contentY()+scrollY);
    }
    private int regionX(DesktopWindowContext<?,?> c,DesktopNativeRegion r){return r.exterior()?c.windowX()+r.x():c.contentX()+layout().padding()+r.x()-scrollX;}
    private int regionY(DesktopWindowContext<?,?> c,DesktopNativeRegion r){return r.exterior()?c.windowY()+r.y():c.contentY()+layout().padding()+r.y()-scrollY;}
    private double nativeX(State s,double x){return ((AutomaticContainerScreenAccessor)s.screen).salts_inventory_update$nativeLeft()+x;}
    private double nativeY(State s,double y){return ((AutomaticContainerScreenAccessor)s.screen).salts_inventory_update$nativeTop()+y;}
    @Override public DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu,State> c,double x,double y){
        if(inspecting||NativeModalLayer.bounds(c.state().screen)!=null)return null;
        if (!folded.isEmpty() && layout().exteriorSourceAt(x - c.windowX(), y - c.windowY())
                .filter(point -> folded.containsKey(point.regionId())).isPresent()) return null;
        DesktopSlotHit custom=call(()->template.slotAt(extension(c),x,y),null);if(custom!=null)return custom;
        var point=sourceAt(c,x,y);if(point.isEmpty())return null;
        // Native screens dispatch active widgets before their underlying slots.
        // A state such as Mowzie's Replenish button can cover an old input cell.
        int nativeId=-1;
        if(template!=null && c.state().screen instanceof DesktopNativeSlotGeometry geometry) {
            nativeId=geometry.desktopSlotAt(point.get().x(),point.get().y());
            if(nativeId<0)return null;
        } else {
            for(var widget:view.widgets())if(widget.visible()&&widget.active()&&DesktopNativeRegion.contains(widget.bounds(),point.get().x(),point.get().y()))return null;
        }
        for(var slot:view.slots())if((nativeId<0||nativeId==slot.menuSlotId())&&retained(c,slot)&&slot.active()&&DesktopNativeRegion.contains(slot.bounds(),point.get().x(),point.get().y())){
            var region=layout().regions().stream().filter(r->r.id().equals(point.get().regionId())).findFirst().orElseThrow();
            if(!region.covers(slot.bounds()))return null;
            return DesktopSlotHit.of(slot.menuSlotId(),regionX(c,region)+slot.bounds().x()-region.source().x()+1,
                regionY(c,region)+slot.bounds().y()-region.source().y()+1);
        }return null;
    }
    private void capture(DesktopRenderContext<AbstractContainerMenu,State> c) {
        State s=c.state();s.tooltip=null;s.tooltipFont=null;s.beginObservation();
        var a=(AutomaticContainerScreenAccessor)s.screen;
        var sourceBounds=new ArrayList<DesktopWindowBounds>();sourceBounds.add(view.imageBounds());for(var r:layout().regions())sourceBounds.add(r.source());
        var capture=DesktopNativeView.union(sourceBounds).orElseThrow();
        var point=inspecting?Optional.<DesktopNativeLayout.Point>empty():sourceAt(c,c.mouseX(),c.mouseY());
        int mx=point.map(p->(int)nativeX(s,p.x())).orElse(-10000),my=point.map(p->(int)nativeY(s,p.y())).orElse(-10000);
        var frame=new AutomaticNativeScope.Frame(s.screen,s,c,c instanceof DesktopInputContext<?,?> input?input:null,s.layout,-a.salts_inventory_update$nativeLeft()-capture.x(),-a.salts_inventory_update$nativeTop()-capture.y());
        try{s.buffer.capture(c,s,frame,capture,mx,my);}finally{s.endObservation();}
    }
    private void paintFragments(DesktopRenderContext<AbstractContainerMenu,State> c,boolean exterior,boolean popups) {
        var overlay = NativeModalLayer.bounds(c.state().screen);
        var regions = layout().regions();
        int firstPopup = regions.size() - popupCount;
        for (int i = popups ? firstPopup : 0; i < (popups ? regions.size() : firstPopup); i++) {
            var r=regions.get(i);
            if (r.exterior()!=exterior) continue;
            var tab = folded.get(r.id());
            if (tab != null) {
                // Use the publisher's pixels, including its cutouts. Live slots stay in the
                // native menu and return to their original positions when the tab reopens.
                tab.render(c, () -> paintPieces(c, r));
                continue;
            }
            var painted=r;
            for(var slot:view.slots())if(retained(c,slot)&&slot.active()&&r.covers(slot.bounds())
                &&!call(()->template.nativeSlotBackground(extension(c),slot.menuSlotId()),true))painted=painted.cut(slot.bounds());
            paintPieces(c, painted);
            for(var slot:view.slots())if(retained(c,slot)&&slot.active()&&r.covers(slot.bounds())){
                var b=slot.bounds();int x=regionX(c,r)+b.x()-r.source().x()+1,y=regionY(c,r)+b.y()-r.source().y()+1;
                NativeModalLayer.slot(c, slot, x, y,
                    call(()->template.nativeSlotBackground(extension(c),slot.menuSlotId()),true), overlay);
            }
        }
    }
    private void paintPieces(DesktopRenderContext<AbstractContainerMenu, State> c, DesktopNativeRegion r) {
        int x = regionX(c, r) - r.source().x(), y = regionY(c, r) - r.source().y();
        for (var piece : r.pieces()) c.state().buffer.paint(c.nativeGraphics(), piece, x + piece.x(), y + piece.y());
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu,State> c) {
        if(!capturedBehindFrame)capture(c);capturedBehindFrame=false;
        run(()->template.renderNativeUnderlay(extension(c)));
        var vp=viewport(c);
        c.withClip(c.contentX(),c.contentY(),vp.width(),vp.height(),()->{
            paintFragments(c,false,false);
            run(()->template.render(extension(c)));
            if(inspecting)inspector.renderSelection(c);
        });
        renderScroll(c);
    }
    private void clampScroll(NativeTemplateViewport vp) {
        scrollX = vp.horizontal() ? Math.max(0, Math.min(scrollX, layout().width() - vp.width())) : 0;
        scrollY = vp.vertical() ? Math.max(0, Math.min(scrollY, layout().height() - vp.height())) : 0;
    }
    private void renderScroll(DesktopRenderContext<?,?> c) {
        var vp = viewport(c);
        int w = vp.width(), h = vp.height(), left = c.contentX(), top = c.contentY();
        if (vp.vertical()) {
            int thumb = Math.min(THUMB_SIZE, h);
            int y = top + DesktopWidgets.thumbOffset(scrollY, layout().height() - h, h - thumb);
            c.fill(left + w + 2, top, left + w + 7, top + h, 0xFF52606A);
            c.fill(left + w + 2, y, left + w + 7, y + thumb, 0xFFE0E8EB);
        }
        if (vp.horizontal()) {
            int thumb = Math.min(THUMB_SIZE, w);
            int x = left + DesktopWidgets.thumbOffset(scrollX, layout().width() - w, w - thumb);
            c.fill(left, top + h + 2, left + w, top + h + 7, 0xFF52606A);
            c.fill(x, top + h + 2, x + thumb, top + h + 7, 0xFFE0E8EB);
        }
    }
    private boolean beginScroll(DesktopWindowContext<?,?> c, MouseButtonEvent e) {
        if (nativePopupAt(e.x() - c.windowX(), e.y() - c.windowY())) return false;
        var vp = viewport(c);
        double x = e.x() - c.contentX(), y = e.y() - c.contentY();
        boolean vertical = vp.vertical() && x >= vp.width() && x < c.contentWidth() && y >= 0 && y < vp.height();
        boolean horizontal = vp.horizontal() && y >= vp.height() && y < c.contentHeight() && x >= 0 && x < vp.width();
        if (!vertical && !horizontal) return false;
        int length = vertical ? vp.height() : vp.width();
        if (e.button() != 0 || length <= THUMB_SIZE) {
            hostScroll = ScrollCapture.INERT;
            return true;
        }
        int max = (vertical ? layout().height() : layout().width()) - length;
        hostScroll = new ScrollCapture(vertical, DesktopWidgets.ScrollbarDrag.begin(
                vertical ? e.y() : e.x(), vertical ? c.contentY() : c.contentX(),
                length - THUMB_SIZE, THUMB_SIZE, vertical ? scrollY : scrollX, max));
        dragScroll(e);
        return true;
    }
    private boolean validTrack(DesktopWindowContext<?,?> c, NativeTemplateViewport vp) {
        return hostScroll.vertical()
                ? vp.vertical() && hostScroll.drag().matches(c.contentY(), vp.height() - THUMB_SIZE, layout().height() - vp.height())
                : vp.horizontal() && hostScroll.drag().matches(c.contentX(), vp.width() - THUMB_SIZE, layout().width() - vp.width());
    }
    private void dragScroll(MouseButtonEvent e) {
        if (hostScroll.drag() == null) return;
        if (hostScroll.vertical()) scrollY = hostScroll.drag().rowAt(e.y());
        else scrollX = hostScroll.drag().rowAt(e.x());
    }
    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu,State> c,MouseButtonEvent e,boolean twice){
        if(inspecting&&inspector.clicked(c,e))return true;
        boolean modal = NativeModalLayer.bounds(c.state().screen) != null;
        if(!modal && beginScroll(c,e))return true;
        if(!modal && call(()->template.mouseClicked(extension(c),e,twice),false))return true;
        if(!modal && template!=null && c.state().screen instanceof DesktopNativeWidgetInput widget
                && call(()->AutomaticNativeScope.call(inputFrame(c,c),
                    ()->widget.desktopWidgetPressed(extension(c),e.x(),e.y(),e.button())),false))return true;
        if(slotAt((DesktopSlotContext)c,e.x(),e.y())!=null)return false;
        var point=sourceAt(c,e.x(),e.y());if(point.isEmpty())return modal;var p=point.get();
        var f=inputFrame(c,c);boolean consumed=AutomaticNativeScope.call(f,()->c.state().screen.mouseClicked(nativeX(c.state(),p.x()),nativeY(c.state(),p.y()),e.button()));
        if(consumed)pointerSource=p;return modal||consumed;
    }
    @Override public boolean mouseReleased(DesktopInputContext<AbstractContainerMenu,State> c,MouseButtonEvent e){
        if(hostScroll != null){hostScroll=null;return true;}
        if(inspecting&&inspector.released(c,e))return true;
        if(NativeModalLayer.bounds(c.state().screen)==null&&call(()->template.mouseReleased(extension(c),e),false))return true;
        var p=pointerSource;pointerSource=null;if(p==null)return false;
        var r=layout().regions().stream().filter(v->v.id().equals(p.regionId())).findFirst().orElse(null);if(r==null)return true;
        double sx=e.x()-regionX(c,r)+r.source().x(),sy=e.y()-regionY(c,r)+r.source().y();
        return AutomaticNativeScope.call(inputFrame(c,c),()->c.state().screen.mouseReleased(nativeX(c.state(),sx),nativeY(c.state(),sy),e.button()));
    }
    @Override public boolean mouseDragged(DesktopInputContext<AbstractContainerMenu,State> c,MouseButtonEvent e,double dx,double dy){
        if(hostScroll != null){dragScroll(e);return true;}
        if(inspecting&&inspector.dragged(c,e))return true;
        if(NativeModalLayer.bounds(c.state().screen)==null&&call(()->template.mouseDragged(extension(c),e,dx,dy),false))return true;
        var p=pointerSource;if(p==null)return false;var r=layout().regions().stream().filter(v->v.id().equals(p.regionId())).findFirst().orElse(null);if(r==null)return true;
        double sx=e.x()-regionX(c,r)+r.source().x(),sy=e.y()-regionY(c,r)+r.source().y();
        return AutomaticNativeScope.call(inputFrame(c,c),()->c.state().screen.mouseDragged(nativeX(c.state(),sx),nativeY(c.state(),sy),e.button(),dx,dy));
    }
    @Override public boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu,State> c,double x,double y,double sx,double sy){
        if(hostScroll != null)return true;
        boolean modal = NativeModalLayer.bounds(c.state().screen) != null;
        if(!modal && call(()->template.mouseScrolled(extension(c),x,y,sx,sy),false))return true;
        if(!modal && !inspecting && template!=null && c.state().screen instanceof DesktopNativeWidgetInput widget
                && call(()->AutomaticNativeScope.call(inputFrame(c,c),
                    ()->widget.desktopWidgetScrolled(extension(c),x,y,sx,sy)),false))return true;
        var p=sourceAt(c,x,y);
        if(modal && p.isEmpty())return true;
        if(!inspecting&&p.isPresent()&&AutomaticNativeScope.call(inputFrame(c,c),()->c.state().screen.mouseScrolled(nativeX(c.state(),p.get().x()),nativeY(c.state(),p.get().y()),sx,sy)))return true;
        if(modal)return true;
        var vp=viewport(c);
        if(c.shiftDown()||sx!=0)scrollX+=(int)((sx!=0?-sx:-sy)*18);else scrollY-=(int)(sy*18);
        clampScroll(vp);
        // A native screen still owns its pixels when a wheel control reaches
        // its limit and returns false. Do not turn that into world/hotbar input.
        return p.isPresent()||vp.horizontal()||vp.vertical();
    }
    @Override public void mouseMoved(DesktopInputContext<AbstractContainerMenu,State> c,double x,double y){
        if(NativeModalLayer.bounds(c.state().screen)==null)run(()->template.mouseMoved(extension(c),x,y));
        var p=inspecting?Optional.<DesktopNativeLayout.Point>empty():sourceAt(c,x,y);
        AutomaticNativeScope.call(inputFrame(c,c),()->{c.state().screen.mouseMoved(p.map(v->nativeX(c.state(),v.x())).orElse(-10000d),p.map(v->nativeY(c.state(),v.y())).orElse(-10000d));return null;});
    }
    private boolean nestedTextInput(DesktopWindowContext<?,?> c) {
        return c.state() instanceof State s&&s.screen instanceof DesktopNativeTextInput input&&input.desktopNativeTextInputFocused();
    }
    @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu,State> c,KeyEvent e){
        if(inspecting&&inspector.key(e))return true;
        if (NativeModalLayer.bounds(c.state().screen) != null) {
            AutomaticNativeScope.call(inputFrame(c,c),()->c.state().screen.keyPressed(e.key(),e.scancode(),e.modifiers()));
            return true;
        }
        if(call(()->template.keyPressed(extension(c),e),false))return true;
        if(nestedTextInput(c))return AutomaticNativeScope.call(inputFrame(c,c),()->c.state().screen.keyPressed(e.key(),e.scancode(),e.modifiers()));
        return super.keyPressed(c,e);
    }
    @Override public boolean keyReleased(DesktopInputContext<AbstractContainerMenu,State> c,KeyEvent e){
        if (NativeModalLayer.bounds(c.state().screen) != null) {
            AutomaticNativeScope.call(inputFrame(c,c),()->c.state().screen.keyReleased(e.key(),e.scancode(),e.modifiers()));
            return true;
        }
        if(call(()->template.keyReleased(extension(c),e),false))return true;
        var focused=c.state().screen.getFocused();return focused!=null&&AutomaticNativeScope.call(inputFrame(c,c),()->focused.keyReleased(e.key(),e.scancode(),e.modifiers()));
    }
    @Override public boolean charTyped(DesktopInputContext<AbstractContainerMenu,State> c,CharacterEvent e){
        if (NativeModalLayer.bounds(c.state().screen) != null) {
            AutomaticNativeScope.call(inputFrame(c,c),()->c.state().screen.charTyped(e.codepoint(),e.modifiers()));
            return true;
        }
        if(call(()->template.charTyped(extension(c),e),false))return true;
        if(nestedTextInput(c))return AutomaticNativeScope.call(inputFrame(c,c),()->c.state().screen.charTyped(e.codepoint(),e.modifiers()));
        return super.charTyped(c,e);
    }
    @Override public boolean wantsTextInput(DesktopWindowContext<AbstractContainerMenu,State> c){return call(()->template.wantsTextInput(extension(c)),false)||super.wantsTextInput(c)||nestedTextInput(c);}
    public boolean hasCarriedActionHint() {
        var lines = initial.tooltip;
        if (lines == null || lines.isEmpty() || inspecting || pointerSource != null || hostScroll != null
                || NativeModalLayer.bounds(initial.screen) != null) return false;
        return call(() -> {
            for (var line : lines) if (!template.isCarriedActionHint(line)) return false;
            return true;
        }, false);
    }

    /** Replay only the native components already approved by hasCarriedActionHint. */
    public boolean appendCarriedActionHint(DesktopRenderContext<AbstractContainerMenu,State> c, int x, int y) {
        return super.appendTooltip(c, x, y);
    }
    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu,State> c,int x,int y){
        if (NativeModalLayer.bounds(c.state().screen) != null) {
            if (sourceAt(c,x,y).isPresent()) super.appendTooltip(c,x,y);
            return true;
        }
        return call(()->template.appendTooltip(extension(c),x,y),false)||super.appendTooltip(c,x,y);
    }
    @Override public RecipeBookComponent createRecipeBook(DesktopWindowContext<AbstractContainerMenu,State> c){var custom=call(()->template.createRecipeBook(extension(c)),null);return custom!=null?custom:super.createRecipeBook(c);}
    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu,State> c,ResourceLocation channel,byte[] data) {
        run(() -> {
            if (!NativeTemplateContexts.dialogReply(template, channel.toString())) {
                template.customPayload(extension(c), channel, data);
                return;
            }
            if (!(c instanceof DesktopInputContext<?,?> input)
                    || !NativeTemplateContexts.canOpenDialog(c.model(), c.state().screen.getMenu(), c.visible(),
                    c.minecraft().screen instanceof com.salts_inventory_update.client.InventoryDesktopScreen
                    || c.minecraft().screen == c.state().screen)) return;
            AutomaticNativeScope.call(inputFrame(c,input), () -> {
                template.customPayload(extension(c), channel, data);
                return null;
            });
        });
    }
    @Override public List<DesktopWindowBounds> textInputBounds(DesktopWindowContext<AbstractContainerMenu,State> c){
        var result=new ArrayList<DesktopWindowBounds>();result.addAll(call(()->template.textInputBounds(extension(c)),List.of()));
        var a=(AutomaticContainerScreenAccessor)c.state().screen;
        var vp = viewport(c);
        for(var child:c.state().screen.children())if(child instanceof net.minecraft.client.gui.components.EditBox w&&w.visible&&w.isFocused()&&w.getWidth()>0&&w.getHeight()>0){
            var b=new DesktopWindowBounds(w.getX()-a.salts_inventory_update$nativeLeft(),w.getY()-a.salts_inventory_update$nativeTop(),w.getWidth(),w.getHeight());
            appendBounds(c, vp, b, result);
        }
        return List.copyOf(result);
    }
    public void appendWidgetBounds(DesktopWindowContext<?, ?> c, List<DesktopWindowBounds> result) {
        var vp = viewport(c);
        for (var widget : view.widgets())
            if (widget.visible() && widget.active()) appendBounds(c, vp, widget.bounds(), result);
    }
    // Keyboard traversal and controller geometry must agree about clipped or tucked widgets.
    private DesktopWindowBounds visibleBounds(DesktopWindowContext<?, ?> c, NativeTemplateViewport vp,
                                              DesktopNativeLayout.Placement placement) {
        if (!placement.interactive() || folded.containsKey(placement.regionId())) return null;
        var p = placement.bounds();
        if (placement.exterior())
            return new DesktopWindowBounds(c.windowX() + p.x(), c.windowY() + p.y(), p.width(), p.height());
        int x = c.contentX() + p.x() - scrollX, y = c.contentY() + p.y() - scrollY;
        int left = Math.max(c.contentX(), x), top = Math.max(c.contentY(), y);
        int right = Math.min(c.contentX() + vp.width(), x + p.width());
        int bottom = Math.min(c.contentY() + vp.height(), y + p.height());
        return right > left && bottom > top ? new DesktopWindowBounds(left, top, right - left, bottom - top) : null;
    }
    private void appendBounds(DesktopWindowContext<?, ?> c, NativeTemplateViewport vp,
                              DesktopWindowBounds source, List<DesktopWindowBounds> result) {
        for (var placement : layout().placements(source)) {
            var bounds = visibleBounds(c, vp, placement);
            if (bounds != null) result.add(bounds);
        }
    }
    @Override public List<DesktopScrollRegion> controllerScrollRegions(DesktopWindowContext<AbstractContainerMenu,State> c){
        var result=new ArrayList<DesktopScrollRegion>();result.addAll(call(()->template.controllerScrollRegions(extension(c)),List.of()));
        var vp=viewport(c);if(vp.vertical())result.add(new DesktopScrollRegion(c.contentX(),c.contentY(),vp.width(),vp.height(),18,scrollY>0,scrollY<layout().height()-vp.height()));
        return List.copyOf(result);
    }
}
