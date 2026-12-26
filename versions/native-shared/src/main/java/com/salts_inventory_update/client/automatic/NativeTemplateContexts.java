package com.salts_inventory_update.client.automatic;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.client.DesktopContainerClient;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** Consumer callbacks see only public interfaces and their own state, never the host's state. */
final class NativeTemplateContexts {
    private NativeTemplateContexts() { }
    static boolean dialogReply(Object template, String channel) {
        return template instanceof DesktopNativeDialog.Replies replies && replies.opensNativeDialog(channel);
    }

    static boolean canOpenDialog(Object liveMenu, Object screenMenu, boolean visible, boolean active) {
        return visible && active && liveMenu != null && liveMenu == screenMenu;
    }

    static boolean runNativeAction(DesktopWindowContext<?,?> context, Consumer<Screen> action) {
        var frame = inputFrame(context);
        return frame != null && invokeAction(frame, action);
    }

    static AutomaticNativeScope.@Nullable Frame inputFrame(DesktopWindowContext<?,?> context) {
        if (!(context instanceof DesktopInputContext<?,?> input) || !context.minecraft().isSameThread()
                || !DesktopContainerClient.isDesktopVisible(context.minecraft())
                || !(context.state() instanceof AutomaticNativeWindow.State owner)
                || !(context.model() instanceof AbstractContainerMenu menu)
                || context.sessionId() != menu.containerId
                || DesktopContainerClient.hostedMenu(context.sessionId()) != menu
                || !canOpenDialog(menu, owner.screen.getMenu(), context.visible(), context.windowHandle().isOpen()))
            return null;
        return new AutomaticNativeScope.Frame(owner.screen, owner, null, input, owner.layout, 0, 0);
    }

    static boolean invokeAction(AutomaticNativeScope.Frame frame, Consumer<Screen> action) {
        if (AutomaticNativeScope.current() != null) return false;
        return AutomaticNativeScope.call(frame, () -> {
            action.accept(frame.screen());
            return true;
        });
    }

    @SuppressWarnings("unchecked")
    static <C> C view(DesktopWindowContext<?,?> context,Object state,DesktopNativeView nativeView,
            java.util.function.BiFunction<Double,Double,java.util.Optional<DesktopNativeLayout.Point>> sourceAt) {
        return (C)Proxy.newProxyInstance(DesktopNativeContext.class.getClassLoader(),new Class<?>[]{
            DesktopNativeContext.class,DesktopRenderContext.class,DesktopInputContext.class,DesktopSlotContext.class},(proxy,method,args)->{
                if(method.getName().equals("state")&&method.getParameterCount()==0)return state;
                if(method.getName().equals("nativeView")&&method.getParameterCount()==0)return nativeView;
                if(method.getName().equals("runNativeAction")&&method.getParameterCount()==1)
                    return runNativeAction(context, (Consumer<Screen>) args[0]);
                if(method.getName().equals("nativeSourceAt")&&method.getParameterCount()==2)return sourceAt.apply((Double)args[0],(Double)args[1]);
                if(method.getName().equals("equals")&&method.getParameterCount()==1)return proxy==args[0];
                if(method.getName().equals("hashCode")&&method.getParameterCount()==0)return System.identityHashCode(proxy);
                if(method.getName().equals("toString")&&method.getParameterCount()==0)return "DesktopNativeContext["+nativeView.screenType()+"]";
                try{return method.invoke(context,args);}
                catch(InvocationTargetException failure){throw failure.getCause();}
            });
    }
}
