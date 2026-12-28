package com.salts_inventory_update.compat.create;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.Rect2i;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Access to upstream-owned state only. No Core implementation or synthetic menus. */
public final class CreateNativeAccess {
    private static final Map<AbstractContainerMenu,WeakReference<AbstractContainerScreen<?>>> SCREENS=new WeakHashMap<>();
    private CreateNativeAccess() { }
    public static void register(AbstractContainerScreen<?> screen) { SCREENS.put(screen.getMenu(),new WeakReference<>(screen)); }
    static AbstractContainerScreen<?> screen(AbstractContainerMenu menu) { var ref=SCREENS.get(menu);return ref==null?null:ref.get(); }
    static void forget(AbstractContainerMenu menu) { SCREENS.remove(menu); }
    static void prepare(AbstractContainerMenu menu,net.minecraft.client.Minecraft mc) {
        var screen=screen(menu);
        if(screen!=null&&screen.getClass().getName().endsWith(".PackagePortScreen")&&field(screen,"addressBox") instanceof EditBox box)box.setWidth(110);
        if(screen!=null&&screen.getClass().getName().endsWith(".SchematicTableScreen")
            &&field(screen,"schematicsArea")!=null&&field(screen,"schematicsLabel") instanceof GuiEventListener label
            &&!screen.children().contains(label)){
            // Upstream's refresh-from-empty path creates the selector but omits
            // its filename label. Rebuild the original screen so both native
            // widgets are registered together, exactly as on a normal reopen.
            screen.resize(mc,mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
        }
        if(screen!=null&&screen.getClass().getName().endsWith(".SchematicTableScreen")
            &&field(screen,"schematicsArea") instanceof AbstractWidget selector){
            Object label=field(screen,"schematicsLabel");
            if(field(label,"text") instanceof net.minecraft.network.chat.Component text
                &&mc.font.width(text)>selector.getWidth()-12){
                // Keep long display names inside the native field. Uploads still
                // use the selector's original, complete filename and file data.
                invoke(label,"setTextAndTrim",text,true,selector.getWidth()-12);
            }
        }
    }
    // Industry updates the selector only when Minecraft.screen is the guide.
    // A desktop can host several guides. Refresh only the one whose ghost book
    // changed and preserve the saved index when the menu is first attached.
    static void prepareGuide(AbstractContainerMenu menu,CreateWindows.State state,net.minecraft.client.Minecraft mc) {
        var view=screen(menu);
        if (view==null) return;
        var book=menu.getSlot(36).getItem();
        boolean changed=state.guideBook==null || !net.minecraft.world.item.ItemStack.matches(state.guideBook,book);
        if (changed || state.guideLabel==null || !view.children().contains(state.guideLabel)) {
            if (!(field(view,"scrollInputLabel") instanceof GuiEventListener label)) return;
            invoke(menu,"updateEnchantments",book);
            invoke(view,"updateScrollInput",changed && state.guideBook!=null);
            state.guideBook=book.copy();
            state.guideLabel=label;
            // Format on selection, leaving the original options and tooltip intact.
            var input=field(view,"scrollInput");
            var options=(List<?>)field(menu,"enchantments");
            boolean empty=book.isEmpty();
            java.util.function.Function<Integer,net.minecraft.network.chat.Component> fit=index->{
                var text=(net.minecraft.network.chat.Component)options.get(index);
                if (mc.font.width(text)<=114) return text;
                if (empty) return net.minecraft.network.chat.Component.translatableWithFallback("gui.none","None");
                invoke(label,"setTextAndTrim",text,false,114);
                return (net.minecraft.network.chat.Component)field(label,"text");
            };
            invoke(input,"format",fit);
            invoke(input,"setState",invoke(input,"getState"));
        }
    }
    public static boolean textFocused(Screen screen) { return focused(screen,0); }
    private static boolean focused(GuiEventListener listener,int depth) {
        if(depth>8)return false;
        if(listener instanceof EditBox box)return box.visible&&box.isFocused();
        if(listener instanceof ContainerEventHandler parent) {
            var child=parent.getFocused();return child!=null&&focused(child,depth+1);
        }
        return false;
    }
    static Object field(Object owner,String name) {
        if(owner==null)return null;
        for(Class<?> t=owner.getClass();t!=null;t=t.getSuperclass())try {
            Field f=t.getDeclaredField(name);f.setAccessible(true);return f.get(owner);
        }catch(NoSuchFieldException absent){}catch(ReflectiveOperationException failure){throw new IllegalStateException(name,failure);}
        return null;
    }
    static Object invoke(Object owner,String name,Object...args) {
        if(owner==null)return null;
        for(Class<?> t=owner.getClass();t!=null;t=t.getSuperclass())for(Method m:t.getDeclaredMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length)try {
            m.setAccessible(true);return m.invoke(owner,args);
        }catch(IllegalArgumentException wrongOverload){}catch(ReflectiveOperationException failure){throw new IllegalStateException(name,failure);}
        return null;
    }
    static boolean editing(AbstractContainerMenu menu) {
        var s=screen(menu);return field(s,"editingItem")!=null||field(s,"editingDestination")!=null||field(s,"editingCondition")!=null;
    }
    static List<?> list(Object owner,String field) { var v=field(owner,field);return v instanceof List<?> l?l:List.of(); }
    static DesktopWindowBounds destinationPopup(Object owner,AbstractContainerScreen<?> screen,DesktopNativeView view) {
        if(!(owner instanceof CommandSuggestions)||screen==null)return null;
        // Minecraft maps private member names differently on each loader. The
        // original suggestions object and its original rectangle are identified
        // by type, so paint and pointer routing use exactly the same live bounds.
        try {
            for(Class<?> type=owner.getClass();type!=null;type=type.getSuperclass())for(var f:type.getDeclaredFields()) {
                if(f.getType().getEnclosingClass()!=CommandSuggestions.class)continue;
                f.setAccessible(true);Object popup=f.get(owner);if(popup==null)continue;
                for(var r:popup.getClass().getDeclaredFields())if(r.getType()==Rect2i.class) {
                    r.setAccessible(true);Rect2i bounds=(Rect2i)r.get(popup);if(bounds==null)return null;
                    // Pair the original widget's public screen coordinates with
                    // the public native view's relative coordinates. This also
                    // works when a loader renames the screen's origin getters.
                    var anchor=screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                        .filter(w->w.getWidth()>0&&w.getHeight()>0).findFirst().orElse(null);
                    if(anchor==null||view.widgets().isEmpty())return null;
                    var relative=view.widgets().get(0).bounds();int x=anchor.getX()-relative.x(),y=anchor.getY()-relative.y();
                    return new DesktopWindowBounds(bounds.getX()-x-1,bounds.getY()-y-1,bounds.getWidth()+2,bounds.getHeight()+2);
                }
            }
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Native destination suggestions",failure);}
        return null;
    }
}
