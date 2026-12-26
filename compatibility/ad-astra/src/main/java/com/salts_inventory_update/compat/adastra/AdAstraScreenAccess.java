package com.salts_inventory_update.compat.adastra;

import com.salts_inventory_update.compat.nativewindows.mixin.AdAstraScreenGeometryAccessor;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.client.gui.components.events.ContainerEventHandler;

/** Upstream-owned widget state only; no Core implementation is accessed. */
public final class AdAstraScreenAccess {
    private static final Map<AbstractContainerMenu,WeakReference<AbstractContainerScreen<?>>> SCREENS=new WeakHashMap<>();
    private AdAstraScreenAccess() { }

    public static int readoutColor(int original) {
        // Use the same lettering as the addon header only in an SIU render.
        return DesktopNativeRenderTarget.current().isPresent() ? 0xffdfdbe3 : original;
    }

    public static void remember(Object screen){
        var nativeScreen=(AbstractContainerScreen<?>)screen;
        SCREENS.put(nativeScreen.getMenu(),new WeakReference<>(nativeScreen));
    }
    static Object screen(AbstractContainerMenu menu){var ref=SCREENS.get(menu);return ref==null?null:ref.get();}
    // Layout runs repeatedly on the render thread. Resolve each publisher method
    // once per concrete type, without retaining the screen or its block entity.
    private static final ClassValue<Map<String, Method>> METHODS = new ClassValue<>() {
        @Override protected Map<String, Method> computeValue(Class<?> type) { return new HashMap<>(); }
    };

    private static Object invoke(Object owner, String name, Object... args) {
        Class<?> type = owner.getClass();
        var methods = METHODS.get(type);
        try {
            var method = methods.get(name);
            if (method == null) {
                method = name.equals("setIndex") ? type.getMethod(name, int.class) : type.getMethod(name);
                methods.put(name, method);
            }
            return method.invoke(owner, args);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(type.getName() + "." + name, error);
        }
    }
    private static final ClassValue<Map<String, java.lang.reflect.Field>> GEOMETRY = new ClassValue<>() {
        @Override protected Map<String, java.lang.reflect.Field> computeValue(Class<?> widget) {
            var fields = new HashMap<String, java.lang.reflect.Field>();
            try {
                // SidedConfigWidget inherits these four coordinates from ContainerWidget.
                for (String name : List.of("width", "height", "x", "y")) {
                    var field = widget.getSuperclass().getDeclaredField(name);
                    field.setAccessible(true);
                    fields.put(name, field);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Ad Astra drawer bounds", failure);
            }
            return fields;
        }
    };

    private static boolean set(Object owner, String name, int value) {
        var field = GEOMETRY.get(owner.getClass()).get(name);
        try {
            if (field.getInt(owner) == value) return false;
            field.setInt(owner, value);
            return true;
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException(name, failure);
        }
    }
    static Object prepare(AbstractContainerMenu menu, AdAstraSpec spec, Object previousPort) {
        Object screen = screen(menu);
        if (screen == null) return null;
        Object side = invoke(screen, "getSideConfigWidget");
        // These invisible port selectors reject clicks outside Gear mode in
        // upstream isValidClickButton. Reflect that real availability in the
        // public widget snapshot so they do not occlude ordinary item slots.
        boolean configuring=((net.minecraft.client.gui.narration.NarratableEntry)side).isActive();
        for(var child:((AbstractContainerScreen<?>)screen).children())
            if(child instanceof AbstractWidget widget&&child.getClass().getName().endsWith(".SlotWidget"))widget.active=configuring;
        boolean sensor = spec.menu.equals("ad_astra_giselle_addon:rocket_sensor");
        if (sensor) ((AdAstraScreenGeometryAccessor) screen).siu$inventoryLabelY(spec.textureHeight + 9);
        if (!configuring) return null;
        boolean moved = false;
        if (sensor) {
            int left = (int) invoke(screen, "leftPos"), top = (int) invoke(screen, "topPos");
            moved = set(side, "width", 162) | set(side, "height", 76) | set(side, "x", left + 7)
                    | set(side, "y", top + spec.textureHeight + 20);
        }
        // ConfigurationEntry.load replaces every entry on a block update. The
        // six buttons retain the old entry unless the native drawer is rebuilt.
        var entries = (List<?>) invoke(invoke(menu, "getEntity"), "getSideConfig");
        var port = entries.get((int) invoke(side, "getIndex"));
        if (moved || port != previousPort) invoke(side, "init");
        return port;
    }
    static void select(AbstractContainerMenu menu,int x,int y){
        for(Object configuration:(List<?>)invoke(menu,"getConfigurations")){
            if(((Number)invoke(configuration,"x")).intValue()!=x||((Number)invoke(configuration,"y")).intValue()!=y)continue;
            invoke(invoke(screen(menu),"getSideConfigWidget"),"setIndex",((Number)invoke(configuration,"index")).intValue());return;
        }
        throw new IllegalStateException("Unmatched native configuration port");
    }
    static Component configurationTitle(AbstractContainerMenu menu){return (Component)invoke(invoke(screen(menu),"getSideConfigWidget"),"getMessage");}
    static List<DesktopWindowBounds> configurationCells(AbstractContainerMenu menu){
        Object screen=screen(menu);int left=((Number)invoke(screen,"leftPos")).intValue(),top=((Number)invoke(screen,"topPos")).intValue();
        var cells=new ArrayList<DesktopWindowBounds>();
        for(var child:((ContainerEventHandler)invoke(screen,"getSideConfigWidget")).children())
            if(child instanceof AbstractWidget w&&w.visible&&w.active)cells.add(new DesktopWindowBounds(w.getX()-left,w.getY()-top,w.getWidth(),w.getHeight()));
        return List.copyOf(cells);
    }
}
