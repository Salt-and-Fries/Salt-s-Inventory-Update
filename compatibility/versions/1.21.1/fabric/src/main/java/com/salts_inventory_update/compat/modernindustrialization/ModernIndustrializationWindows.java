package com.salts_inventory_update.compat.modernindustrialization;

import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Native MI machines and pipe editors, inside the approved SIU frames. */
public final class ModernIndustrializationWindows {
    private static final RegistrationSet<String> BOUND = new RegistrationSet<>();
    private static final RegistrationSet<String> INSTALLED = new RegistrationSet<>();
    private ModernIndustrializationWindows() { }
    public static void initializeCommon(){bind();DesktopEnvironment.onServerStarting(server->bind());}
    public static void initializeClient(){install();DesktopClientApi.onClientStarted(client->{bind();install();});}
    private static boolean supported(String path){return Set.of("machine","forge_hammer","item_pipe","fluid_pipe").contains(path);}
    @SuppressWarnings({"unchecked","rawtypes"}) private static synchronized void bind(){
        for(var type:BuiltInRegistries.MENU){
            var id=BuiltInRegistries.MENU.getKey(type);
            if(id==null||!id.getNamespace().equals("modern_industrialization")||!supported(id.getPath())||!BOUND.add(id.toString()))continue;
            DesktopMenuBindings.register(type,new DesktopMenuBindings.SlotAccess(){
                @Override public int size(AbstractContainerMenu menu){return menu.slots.size();}
                @Override public boolean isVirtualSlot(AbstractContainerMenu menu,Slot slot){
                    String name=slot.getClass().getName();
                    return name.endsWith("$FilterSlot")||name.endsWith("$ConfigurableFluidSlot")
                            ||name.endsWith(".MEHatchConfigSlot");
                }
            },!id.getPath().equals("forge_hammer"),null,null,new DesktopMenuBindings.GesturePolicy(){
                @Override public boolean useNativeQuickMove(AbstractContainerMenu menu){return true;}
                @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu,Slot slot){return false;}
            });
            // Recipe inputs, locked/capacity-limited cells and pipe filters are
            // native machine configuration, not a sortable chest inventory.
            DesktopMenuBindings.registerStorage(type,(menu,slot)->false);
            ModernIndustrializationPackets.register((net.minecraft.world.inventory.MenuType)type,id.getPath());
        }
    }
    private static synchronized void install(){
        for(var type:BuiltInRegistries.MENU){
            var id=BuiltInRegistries.MENU.getKey(type);
            if(id==null||!id.getNamespace().equals("modern_industrialization")||!supported(id.getPath())||!INSTALLED.add(id.toString()))continue;
            DesktopClientApi.registerNativeMatcher(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat","modern-industrialization/"+id.getPath()),
                100,Set.of(type),lookup->true,lookup->new Template(id.getPath().equals("machine") && DesktopEnvironment.isModLoaded("jei")));
        }
    }
    private static final class State {DesktopNativeLayout layout;}
    private record Template(boolean supportsGhostIngredients)
            implements DesktopNativeTemplate<AbstractContainerMenu,State>, DesktopWindowPresentation {
        @Override public State createState(DesktopWindowSetupContext<AbstractContainerMenu> c){return new State();}
        @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu,State> c){
            return new DesktopWindowSurface(DesktopSurfaceMode.SALT,new DesktopInsets(6,22,6,6),true,List.of(),DesktopViewportPolicy.CLAMP);
        }
        @Override public void opened(DesktopWindowContext<AbstractContainerMenu,State> c) {
            ModernIndustrializationClient.open(c.model());
            if (supportsGhostIngredients && c.model() instanceof NativeCraftingOwner target
                    && c instanceof DesktopNativeContext<?, ?> owner
                    && ModernIndustrializationClient.field(c.model(), "components") instanceof Iterable<?> components) {
                for (var component : components) {
                    if (component.getClass().getSimpleName().equals("ReiSlotLockingClient")) {
                        target.siu$recipeOwner(owner);
                        break;
                    }
                }
            }
        }
        @Override public void closed(DesktopWindowContext<AbstractContainerMenu,State> c) {
            if (c.model() instanceof NativeCraftingOwner target) target.siu$recipeOwner(null);
            ModernIndustrializationClient.close(c.model());
        }
        @Override public void prepareLayout(DesktopWindowContext<AbstractContainerMenu,State> c){ModernIndustrializationClient.prepare(c.model());}
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu,State> c){
            return c.state().layout=ModernIndustrializationLayouts.layout(c);
        }
        @Override public void renderBehindFrame(DesktopRenderContext<?,?> c){if(c.state() instanceof State state)ModernIndustrializationPanels.paint(c,state.layout);}
        @Override public List<DesktopWindowRegion> externalRegions(DesktopWindowContext<?,?> c){
            if(!(c.state() instanceof State state)||state.layout==null)return List.of();
            return state.layout.regions().stream().filter(DesktopNativeRegion::exterior).map(r->DesktopWindowRegion.visual(
                r.id().equals("native-shape-tray")?r.x()+r.source().width()-4:r.x(),r.y()+4,4,r.source().height()-4)).toList();
        }
        @Override public void renderOverlay(DesktopRenderContext<AbstractContainerMenu,State> c){
            if(c.fontWidth(c.originalTitle())>c.windowWidth()-42&&c.mouseX()>=c.windowX()+6&&c.mouseX()<c.windowX()+c.windowWidth()-34
                &&c.mouseY()>=c.windowY()+3&&c.mouseY()<c.windowY()+18)c.tooltip(c.originalTitle(),c.mouseX(),c.mouseY());
        }
        @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu,State> c, MouseButtonEvent e, boolean twice) {
            return c instanceof DesktopNativeContext<?,?> owner && HatchInput.click(owner, e);
        }
        @Override public boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu,State> c, double x, double y, double sx, double sy) {
            return c instanceof DesktopNativeContext<?,?> owner && HatchInput.scroll(owner, x, y, sy, c.shiftDown());
        }
        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu,State> c, KeyEvent e) {
            return c instanceof DesktopNativeContext<?,?> owner && HatchInput.key(owner, e);
        }
        @Override public String layoutRevision(DesktopWindowContext<AbstractContainerMenu,State> c){return "mi-native-2";}
    }
}
