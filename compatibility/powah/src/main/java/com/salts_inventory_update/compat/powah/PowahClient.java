package com.salts_inventory_update.compat.powah;

import com.salts_inventory_update.compat.RegistrationSet;
import com.mojang.blaze3d.platform.NativeImage;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.powah.PowahWindows.Kind;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Approved working panels, native ghost icons and complete attached controls. */
public final class PowahClient {
    private static final DesktopChromeMetrics METRICS=new DesktopChromeMetrics(22,7,7,11,11,3,5,5,0);
    private static final RegistrationSet<Kind> INSTALLED = new RegistrationSet<>();
    private static final Map<PowahLayout.Atlas,List<DesktopWindowBounds>> MASKS=new HashMap<>();
    private static final Map<AbstractContainerMenu,DesktopInputContext<AbstractContainerMenu,State>> CONTEXTS=new IdentityHashMap<>();
    /** Positional publisher actions can only originate from their matching live
     * native working panel. No unrelated full-screen UI is intercepted. */
    public static boolean send(Object message) {
        int id=PowahPackets.index(message);
        if(id<0||id==4||DesktopClientApi.currentWorkspace().isEmpty())return false;
        var pos=(net.minecraft.core.BlockPos)PowahWindows.invoke(message,"pos");
        for(var entry:CONTEXTS.entrySet())if(entry.getValue().windowHandle().isOpen()&&PowahWindows.tile(entry.getKey()).getBlockPos().equals(pos)) {
            var c=entry.getValue();c.sendPayload(PowahWindows.ACTION,PowahPackets.encode(message,c.minecraft().player));return true;
        }
        return false;
    }
    public static boolean sendTank(Object menu,boolean drain) {
        var c=CONTEXTS.get(menu);
        if(c==null||!c.windowHandle().isOpen()||DesktopClientApi.currentWorkspace().isEmpty())return false;
        try {
            Object message=Class.forName(PowahPackets.PREFIX+"InteractWithTankPacket").getConstructor(int.class,boolean.class)
                .newInstance(((AbstractContainerMenu)menu).containerId,drain);
            c.sendPayload(PowahWindows.ACTION,PowahPackets.encode(message,c.minecraft().player));return true;
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Powah tank action",failure);}
    }
    private PowahClient() { }
    public static void initializeClient(){install();DesktopClientApi.onClientStarted(mc -> install());}

    private static synchronized void install() {
        PowahWindows.bind();
        for(var kind:Kind.values()) {
            var type=NativeMenuSupport.type("powah:"+kind.path);
            if(type==null||!INSTALLED.add(kind))continue;
            DesktopMenuFactories.register(type,(mc,player,id,data)->PowahWindows.create(kind,id,player.getInventory(),data));
            DesktopClientApi.registerNativeMatcher(Identifier.fromNamespaceAndPath("salts_inventory_compat","powah/"+kind.path),100,
                Set.of(type),lookup->true,lookup->new Template(kind));
        }
    }
    public static void reloadResources() {
        Minecraft.getInstance().execute(() -> {
            MASKS.clear();
            PowahChrome.reload();
        });
    }

    private static List<DesktopWindowBounds> readMask(PowahLayout.Atlas atlas) {
        var texture = Identifier.parse(atlas.path());
        var resources = Minecraft.getInstance().getResourceManager();
        try (var stream = resources.getResource(texture).orElseThrow().open();
             var image = NativeImage.read(stream)) {
            return atlas.cutouts(image.getWidth(), image.getHeight(), image::getPixel);
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot load Powah artwork mask " + texture, failure);
        }
    }

    public static final class State {final PowahChrome chrome=new PowahChrome();}
    private record Template(Kind kind)implements DesktopNativeTemplate<AbstractContainerMenu,State> {
        @Override public State createState(DesktopWindowSetupContext<AbstractContainerMenu> c){return new State();}
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, State> c) {
            return PowahLayout.compose(kind, c.fontWidth(c.originalTitle()),
                atlas -> MASKS.computeIfAbsent(atlas, PowahClient::readMask));
        }
        @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu,State> c){return new DesktopWindowSurface(DesktopSurfaceMode.SALT,PowahLayout.INSETS,true,List.of(),DesktopViewportPolicy.CLAMP);}
        @Override public DesktopWindowDecoration<AbstractContainerMenu,State> decoration(DesktopWindowContext<AbstractContainerMenu,State> c){
            return new DesktopWindowDecoration<>() {
                @Override public DesktopChromeMetrics metrics(){return METRICS;}
                @Override public void render(DesktopRenderContext<AbstractContainerMenu,State> draw,List<DesktopControlState> controls){draw.state().chrome.paint(draw,controls,kind==Kind.ENDER_CELL);}
            };
        }
        @Override public void closed(DesktopWindowContext<AbstractContainerMenu,State> c){CONTEXTS.remove(c.model());c.state().chrome.close();}
        @Override @SuppressWarnings("unchecked")public void opened(DesktopWindowContext<AbstractContainerMenu,State> c){CONTEXTS.put(c.model(),(DesktopInputContext<AbstractContainerMenu,State>)c);}
        @Override public String layoutRevision(DesktopWindowContext<AbstractContainerMenu,State> c){return "powah-reviewed-native-1:"+kind.path;}
    }
}
