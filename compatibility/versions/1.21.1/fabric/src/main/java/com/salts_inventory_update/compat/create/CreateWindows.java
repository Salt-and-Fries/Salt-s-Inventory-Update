package com.salts_inventory_update.compat.create;

import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.*;
import com.salts_inventory_update.compat.create.CreatePresentation.Kind;
import com.salts_inventory_update.compat.create.CreatePresentation.State;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Approved Create-family compositions, with original menus and original actions. */
public final class CreateWindows {
    private static final Map<String,Kind> MENUS=Map.ofEntries(
        Map.entry("create:toolbox",Kind.TOOLBOX),Map.entry("railways:mounted_toolbox",Kind.MOUNTED_TOOLBOX),
        Map.entry("create:schematicannon",Kind.SCHEMATICANNON),Map.entry("create:schematic_table",Kind.SCHEMATIC_TABLE),
        Map.entry("create:crafting_blueprint",Kind.BLUEPRINT),Map.entry("create:package_port",Kind.FROGPORT),
        Map.entry("create:redstone_requester",Kind.REQUESTER),Map.entry("create:stock_keeper_category",Kind.CATEGORIES),
        Map.entry("create:stock_keeper_request",Kind.STOCK),Map.entry("create:factory_panel_set_item",Kind.GAUGE),
        Map.entry("create:filter",Kind.FILTER),Map.entry("create:attribute_filter",Kind.ATTRIBUTE),
        Map.entry("create:package_filter",Kind.PACKAGE_FILTER),Map.entry("create:linked_controller",Kind.CONTROLLER),
        Map.entry("create:schedule",Kind.SCHEDULE),Map.entry("createbigcannons:autocannon_ammo_container",Kind.AMMO),
        Map.entry("createbigcannons:set_timed_fuze",Kind.TIMED_FUZE),Map.entry("createbigcannons:set_proximity_fuze",Kind.PROXIMITY_FUZE),
        Map.entry("createbigcannons:set_delayed_inertia_fuze",Kind.INERTIA_FUZE),Map.entry("createbigcannons:set_delayed_impact_fuze",Kind.IMPACT_FUZE));
    private static final RegistrationSet<String> BOUND = new RegistrationSet<>();
    private static final RegistrationSet<String> INSTALLED = new RegistrationSet<>();
    private CreateWindows() { }
    public static void initializeCommon(){bind();DesktopEnvironment.onServerStarting(server->bind());}
    public static void initializeClient(){install();DesktopClientApi.onClientStarted(mc->{bind();install();});}
    private static boolean ghost(Kind k){return switch(k){case FILTER,ATTRIBUTE,BLUEPRINT,CONTROLLER,SCHEDULE,GAUGE,REQUESTER->true;default->false;};}
    @SuppressWarnings({"rawtypes","unchecked"})
    private static synchronized void bind(){
        for(var entry:MENUS.entrySet()){
            var id=ResourceLocation.parse(entry.getKey());if(BOUND.contains(entry.getKey())||!BuiltInRegistries.MENU.containsKey(id))continue;
            var type=BuiltInRegistries.MENU.get(id);var kind=entry.getValue();
            DesktopEnvironment.registerIntegration(id.getNamespace(),()->{
                DesktopMenuBindings.register(type,new DesktopMenuBindings.SlotAccess(){
                    @Override public int size(AbstractContainerMenu menu){return menu.slots.size();}
                    @Override public boolean isVirtualSlot(AbstractContainerMenu menu,Slot slot){return ghost(kind)&&!isPlayer(menu,slot);}
                    private boolean isPlayer(AbstractContainerMenu menu,Slot slot){return slot.container instanceof net.minecraft.world.entity.player.Inventory;}
                },true,CreateOwners::source,null,new DesktopMenuBindings.GesturePolicy(){
                    @Override public boolean useNativeQuickMove(AbstractContainerMenu menu){return true;}
                    @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu,Slot slot){return false;}
                    @Override public boolean canQuickCraft(AbstractContainerMenu menu,Slot slot,ItemStack carried){return !DesktopMenuBindings.isVirtualSlot(menu,slot)&&AbstractContainerMenu.canItemQuickReplace(slot,carried,true);}
                    @Override public boolean allowsPickupAll(AbstractContainerMenu menu,ItemStack stack,Slot slot){return !DesktopMenuBindings.isVirtualSlot(menu,slot);}
                });
                // Grouped toolbox summaries and ghost rules cannot be sorted as
                // ordinary storage. Only the actual package inventory opts in.
                DesktopMenuBindings.registerStorage(type,(menu,slot)->kind==Kind.FROGPORT&&!(slot.container instanceof net.minecraft.world.entity.player.Inventory));
                com.salts_inventory_update.api.desktop.DesktopItemSources.register(type,CreateOwners::itemSource);
                CreatePackets.register((MenuType)type,entry.getKey());
            });BOUND.add(entry.getKey());
        }
    }
    private static synchronized void install(){
        for(var entry:MENUS.entrySet()){
            var id=ResourceLocation.parse(entry.getKey());if(INSTALLED.contains(entry.getKey())||!BuiltInRegistries.MENU.containsKey(id))continue;
            var type=BuiltInRegistries.MENU.get(id);
            DesktopEnvironment.registerIntegration(id.getNamespace(),()->DesktopClientApi.registerNativeMatcher(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat","create-overhaul/"+id.getNamespace()+"/"+id.getPath()),100,
                Set.of(type),lookup->true,lookup->new Template(entry.getValue())));
            INSTALLED.add(entry.getKey());
        }
    }
    private static final class Template extends CreatePresentation {
        Template(Kind kind) { super(kind); }
        @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu,State> c,com.salts_inventory_update.api.client.input.MouseButtonEvent e,boolean twice){
            this.prepareAddressInput(c);
            int header=c.state().headerHeight;
            if(kind==Kind.FROGPORT&&e.x()>=c.windowX()+124&&e.x()<c.windowX()+137&&e.y()>=c.windowY()+header-14&&e.y()<c.windowY()+header-1){
                var screen=CreateNativeAccess.screen(c.model());
                if(CreateNativeAccess.field(screen,"addressBox") instanceof EditBox box){boolean editing=!box.isFocused();screen.setFocused(editing?box:null);box.setFocused(editing);return true;}
            }
            return false;
        }
        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu,State> c,com.salts_inventory_update.api.client.input.KeyEvent e){
            this.prepareAddressInput(c);return false;
        }
        @Override public boolean charTyped(DesktopInputContext<AbstractContainerMenu,State> c,com.salts_inventory_update.api.client.input.CharacterEvent e){
            this.prepareAddressInput(c);return false;
        }
        private void prepareAddressInput(DesktopInputContext<AbstractContainerMenu,State> c){
            if(kind!=Kind.PACKAGE_FILTER)return;
            var screen=CreateNativeAccess.screen(c.model());
            if(!(CreateNativeAccess.field(screen,"addressBox") instanceof EditBox box))return;
            box.setResponder(value->{
                // Match PackageFilterScreen.onAddressEdited's local mirror,
                // then retain the complete desired value until its turn to send.
                try{
                    var field=c.model().getClass().getDeclaredField("address");
                    if(field.getType()!=String.class)throw new IllegalStateException("Unsupported native package address field");
                    field.setAccessible(true);field.set(c.model(),value);
                }
                catch(ReflectiveOperationException failure){throw new IllegalStateException("Native package address field",failure);}
                var buffer=new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
                try{
                    buffer.writeUtf(value,32767);byte[] data=new byte[buffer.readableBytes()];buffer.readBytes(data);
                    c.sendPayload(ResourceLocation.fromNamespaceAndPath("minecraft","rename_item"),data);
                }finally{buffer.release();}
            });
        }
        @Override public void closed(DesktopWindowContext<AbstractContainerMenu,State> c){
            if(kind==Kind.STOCK)CreateStockClose.closeStock(c);
            CreateNativeAccess.forget(c.model());
        }
    }
}
