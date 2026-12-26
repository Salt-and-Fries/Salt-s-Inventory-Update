package com.salts_inventory_update.compat.create;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.create.CreatePresentation.State;
import java.util.*;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Shared native art and slot geometry. Each port owns its menu factory and input. */
abstract class CreatePresentation implements DesktopNativeTemplate<AbstractContainerMenu, State>, DesktopWindowPresentation {
    enum Kind { TOOLBOX,MOUNTED_TOOLBOX,SCHEMATICANNON,SCHEMATIC_TABLE,BLUEPRINT,FROGPORT,REQUESTER,CATEGORIES,STOCK,GAUGE,FILTER,ATTRIBUTE,PACKAGE_FILTER,CONTROLLER,SCHEDULE,AMMO,TIMED_FUZE,PROXIMITY_FUZE,INERTIA_FUZE,IMPACT_FUZE }
    static final class State { boolean settings,editing,renaming;int ruleCount,ruleScroll,headerHeight=14;DesktopWindowBounds nameSource;DesktopNativeLayout layout; }
    final Kind kind;

    CreatePresentation(Kind kind) { this.kind = kind; }

    @Override public State createState(DesktopWindowSetupContext<AbstractContainerMenu> c){return new State();}
    @Override public void prepareLayout(DesktopWindowContext<AbstractContainerMenu,State> c){CreateNativeAccess.prepare(c.model(),c.minecraft());}
    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu,State> c){
        var p=CreateLayouts.build(kind,c.nativeView(),c.model(),c.state());
        c.state().headerHeight=kind==Kind.SCHEMATICANNON?15:CreateNativeFrame.of(kind,c.state(),c.model()).height;
        c.state().layout=p;return p;
    }
    @Override public List<DesktopWindowRegion> externalRegions(DesktopWindowContext<?,?> c){
        return kind==Kind.CATEGORIES&&c.state() instanceof State state&&state.editing?List.of(DesktopWindowRegion.visual(204,97,48,48)):List.of();
    }
    @Override public void renderBehindFrame(DesktopRenderContext<?,?> c){
        if(kind==Kind.CATEGORIES&&c.state() instanceof State state&&state.editing){
            // Same native item, scale and anchor as Create's renderForeground,
            // without capturing its full-screen modal gradient around it.
            var stack=CreatePlatform.stockTicker();
            c.withTransform(c.windowX()+204,c.windowY()+97,3f,()->c.item(stack,0,0));
        }
    }
    @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu,State> c){
        if(kind==Kind.SCHEMATICANNON)return SchematicannonChrome.SURFACE;
        var frame=CreateNativeFrame.of(kind,c.state(),c.model());var surface=frame.surface();
        if(kind==Kind.FROGPORT){
            var controls=new ArrayList<DesktopWindowRegion>();
            controls.add(new DesktopWindowRegion(124,frame.height-14,13,13,true,true,true,DesktopHitRole.CONTROL));
            if(c.state()!=null&&c.state().renaming)controls.add(new DesktopWindowRegion(12,frame.height-11,110,10,true,true,true,DesktopHitRole.CONTROL));
            return surface.withRegions(controls);
        }
        return surface;
    }
    @Override public DesktopWindowDecoration<AbstractContainerMenu,State> decoration(DesktopWindowContext<AbstractContainerMenu,State> c){
        if(kind==Kind.SCHEMATICANNON)return new DesktopWindowDecoration<>() {
            @Override public DesktopChromeMetrics metrics(){return SchematicannonChrome.METRICS;}
            @Override public void render(DesktopRenderContext<AbstractContainerMenu,State> draw,List<DesktopControlState> controls){SchematicannonChrome.paint(draw,controls,title(draw));}
        };
        var frame=CreateNativeFrame.of(kind,c.state(),c.model());
        return new DesktopWindowDecoration<>() {
            @Override public DesktopChromeMetrics metrics(){return frame.metrics();}
            @Override public void render(DesktopRenderContext<AbstractContainerMenu,State> draw,List<DesktopControlState> controls){frame.paint(draw,controls,title(draw));}
        };
    }
    @Override public void renderNativeUnderlay(DesktopRenderContext<AbstractContainerMenu,State> c){
        if(kind==Kind.SCHEMATICANNON)return;
        var body=c.state().layout.regions().stream().filter(r->r.id().equals("native-panel")).findFirst().orElseThrow();
        int x=c.contentX()+body.x(),y=c.contentY()+body.y();
        if(kind==Kind.TOOLBOX||kind==Kind.MOUNTED_TOOLBOX)
            c.texture(CreatePlatform.id("create","textures/gui/toolbox.png"),x,y+133,0,147,188,24,188,24,256,256);
        if(kind==Kind.SCHEDULE&&c.state().editing)
            c.texture(CreatePlatform.id("create","textures/gui/schedule_2.png"),x,y+68,0,82,256,7,256,7,256,256);
    }
    @Override public Component title(DesktopWindowContext<AbstractContainerMenu,State> c){
        Component original=c.originalTitle();var screen=CreateNativeAccess.screen(c.model());
        if(kind==Kind.SCHEMATIC_TABLE){
            boolean uploading=Boolean.TRUE.equals(CreateNativeAccess.field(CreateNativeAccess.field(c.model(),"contentHolder"),"isUploading"));
            String status=uploading?"uploading":c.model().getSlot(1).hasItem()?"finished":null;
            if(status!=null&&CreateNativeAccess.field(screen,status) instanceof Component text)return text;
        }
        if(kind==Kind.FROGPORT){
            if(CreateNativeAccess.field(screen,"addressBox") instanceof EditBox box&&!box.getValue().isBlank())return Component.literal(box.getValue());
            if(CreateNativeAccess.field(screen,"icon") instanceof ItemStack stack)return stack.getHoverName();
        }
        if(kind==Kind.CATEGORIES)return c.state()!=null&&c.state().editing?Component.translatable("create.gui.stock_ticker.category_editor"):Component.translatable("block.create.stock_ticker");
        if(kind==Kind.STOCK)return Component.translatable("create.gui.stock_keeper.title");
        if(kind==Kind.GAUGE)return Component.translatable("create.gui.factory_panel.place_item_to_monitor");
        if(kind==Kind.REQUESTER)return Component.translatable("block.create.redstone_requester");
        if(kind==Kind.SCHEDULE&&c.state()!=null&&c.state().editing)return Component.translatable(CreateNativeAccess.field(screen,"editingCondition")!=null?"create.schedule.condition.editor":"create.schedule.instruction.editor");
        if(kind==Kind.MOUNTED_TOOLBOX)return original.copy().append(" - Mounted");
        return original;
    }
    @Override public void render(DesktopRenderContext<AbstractContainerMenu,State> c){
        var state=c.state();var screen=CreateNativeAccess.screen(c.model());int x=c.contentX(),y=c.contentY();
        if(kind==Kind.TOOLBOX||kind==Kind.MOUNTED_TOOLBOX){
            var view=((DesktopNativeContext<?,?>)c).nativeView();
            for(var s:view.slots())if(!s.player()&&s.bounds().x()>=0&&s.menuSlotId()%4==0){
                int index=s.menuSlotId()/4;var nativeStack=CreateNativeAccess.invoke(c.model(),"getFilter",index);
                var count=CreateNativeAccess.invoke(c.model(),"totalCountInCompartment",index);
                var slot=c.menuSlot(s.menuSlotId());ItemStack stack=slot!=null&&!slot.getItem().isEmpty()?slot.getItem():nativeStack instanceof ItemStack item?item:ItemStack.EMPTY;
                for(var place:state.layout.placements(s.bounds()))if(!stack.isEmpty())c.virtualItem(stack,count instanceof Number n?n.longValue():stack.getCount(),x+place.bounds().x()+1,y+place.bounds().y()+1);
            }
        }
    }
    @Override public String layoutRevision(DesktopWindowContext<AbstractContainerMenu,State> c){return kind==Kind.SCHEMATICANNON?"schematicannon-native-frame-1":"create-native-frame-2:"+kind+":"+(c.state()!=null&&c.state().renaming);}
}
