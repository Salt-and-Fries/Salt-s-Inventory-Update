package com.salts_inventory_update.compat.ae2.nativeview;

import static com.salts_inventory_update.compat.ae2.nativeview.AddonFields.optionalField;
import static com.salts_inventory_update.compat.ae2.nativeview.RequesterAccess.invoke;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;

import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.server.desktop.*;
import com.salts_inventory_update.compat.ae2.menu.MenuPacketScope;
import io.netty.buffer.Unpooled;
import java.util.Set;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Adapts the addon's screen-global packets without changing its request model. */
public final class RequesterDesktop {
    public static final ResourceLocation SYNC=ResourceLocation.fromNamespaceAndPath("salts_inventory_compat","requester/sync");
    private static final ResourceLocation ACTION=ResourceLocation.fromNamespaceAndPath("salts_inventory_compat","requester/action");
    private RequesterDesktop() { }

    /** Finish the addon's custom background with its original inventory footer. */
    public static void extractContent(appeng.client.gui.AEBaseScreen<?> screen,com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor graphics,int mouseX,int mouseY) {
        if(!supports(screen)||!screen.usesAeDesktopLayout()||screen.desktopInventoryCut()==0){
            screen.extractDesktopContent(graphics,mouseX,mouseY);return;
        }
        var body=screen.desktopContentBounds();var nativeGraphics=graphics.unwrap();
        nativeGraphics.enableScissor(body.getX(),body.getY(),body.getX()+body.getWidth(),body.getY()+Math.max(0,body.getHeight()-4));
        try{screen.extractDesktopContent(graphics,mouseX,mouseY);}finally{nativeGraphics.disableScissor();}
        // Older builds supply per-screen textures. Current builds share one main sheet
        // and only draw a separate right rail when there are more rows to scroll.
        var legacy = optionalField(screen, "texture");
        var footer = (net.minecraft.client.renderer.Rect2i) (legacy != null
                ? invoke(screen, "getFooterBounds") : AddonFields.field(screen, "FOOTER_BBOX"));
        var texture = (net.minecraft.resources.ResourceLocation) (legacy != null
                ? legacy : AddonFields.field(screen, "TEXTURE"));
        // The shared sheet includes a transparent last row. End the main panel and the
        // optional rail with a single continuous four-pixel border from the opaque art.
        int height = footer.getHeight() - (legacy == null ? 1 : 0);
        var source = appeng.client.gui.style.Blitter.texture(texture, 256, 256)
                .src(footer.getX(), footer.getY(), footer.getWidth(), height);
        com.salts_inventory_update.compat.ae2.nativeview.style.DesktopFrameEdges.bottom(
                graphics, source, Math.min(176, footer.getWidth()), body.getX(), body.getY() + body.getHeight() - 4,
                AENativeWidgets.visibleWidth(screen, body.getWidth()));
    }
    private static boolean supports(Object menu){return menu.getClass().getName().startsWith("com.almostreliable.merequester.");}
    public static void register(MenuType<AEBaseMenu> type) {
        var id=net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type);
        // AE2's builder owns these registry IDs even though the addon supplies
        // the menu classes and custom packets.
        if(id==null||!Set.of("ae2:requester","ae2:requester_terminal","merequester:requester","merequester:requester_terminal","merequester:wireless_requester_terminal").contains(id.toString()))return;
        DesktopServerApi.registerNativePayload(type,ACTION,c->{
            if(!supports(c.menu())||!c.menu().stillValid(c.player()))return;
            var b=DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(c.data()),c.player().registryAccess());
            try {
                int kind=b.readUnsignedByte();long owner=b.readLong();int slot=b.readVarInt();
                if(slot<0)return;
                var tracker=invoke(c.menu(),"getRequestTracker",owner);
                if(tracker==null||((Number)invoke(tracker,"getId")).longValue()!=owner||slot>=((Number)invoke(invoke(tracker,"getServer"),"size")).intValue())return;
                if(kind==0){boolean enabled=b.readBoolean();if(b.isReadable())return;invoke(c.menu(),"updateRequesterState",owner,slot,enabled);}
                else if(kind==1){long amount=b.readLong(),batch=b.readLong();if(b.isReadable()||amount<0||batch<0)return;invoke(c.menu(),"updateRequesterNumbers",owner,slot,amount,batch);}
                else if(kind==2){var stack=ItemStack.OPTIONAL_STREAM_CODEC.decode(b);if(b.isReadable())return;invoke(c.menu(),"applyDragAndDrop",c.player(),slot,owner,stack);}
                c.broadcastChanges();
            } finally { b.release(); }
        });
    }
    public static void update(DesktopServerSessionContext<AEBaseMenu, ?> context) {
        if (!supports(context.menu())) return;
        RequesterSync.update(context, manager -> (CompoundTag) invoke(manager, "serializeNBT", context.player().registryAccess()));
    }

    public static void receive(Object screen,byte[] bytes) {
        if(!supports(screen))return;
        var b=new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try {var data=b.readNbt();if(data==null||b.isReadable())throw new IllegalArgumentException("Invalid requester snapshot");
            if(data.getBoolean("reset"))invoke(screen,"updateFromMenu",true,-1L,new CompoundTag());
            for(var entry:data.getList("entries",Tag.TAG_COMPOUND)){var row=(CompoundTag)entry;invoke(screen,"updateFromMenu",false,row.getLong("id"),row.getCompound("data"));}
        }finally{b.release();}
    }
    private static boolean send(int kind,long owner,int slot,java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> tail) {
        Object current=MenuPacketScope.current();if(!(current instanceof AEBaseMenu menu)||!supports(menu))return false;
        var b=DesktopPayloadCodecs.wrap(Unpooled.buffer(),net.minecraft.client.Minecraft.getInstance().level.registryAccess());try{b.writeByte(kind);b.writeLong(owner);b.writeVarInt(slot);tail.accept(b);byte[] bytes=new byte[b.readableBytes()];b.readBytes(bytes);AEWindow.sendAddonPayload(menu,ACTION,bytes);return true;}finally{b.release();}
    }
    public static boolean state(long id,int slot,boolean enabled){return send(0,id,slot,b->b.writeBoolean(enabled));}
    public static boolean numbers(long id,int slot,long amount,long batch){return send(1,id,slot,b->{b.writeLong(amount);b.writeLong(batch);});}
    public static boolean drop(long id,int slot,ItemStack stack){return send(2,id,slot,b->ItemStack.OPTIONAL_STREAM_CODEC.encode(b,stack));}
    /** Newer Requester releases send their records directly through NeoForge. */
    public static boolean routePacket(Object packet) {
        Object current=MenuPacketScope.current();
        if(!(current instanceof AEBaseMenu)||!supports(current))return false;
        if(packet instanceof appeng.core.network.ServerboundPacket action){
            NativeMenuPacketScope.send(action);return true;
        }
        if(packet.getClass().getName().equals("com.almostreliable.merequester.network.DragAndDropPacket")){
            return drop(((Number)invoke(packet,"requesterId")).longValue(),((Number)invoke(packet,"requestIndex")).intValue(),(ItemStack)invoke(packet,"item"));
        }
        if(packet.getClass().getName().equals("com.almostreliable.merequester.network.RequestUpdatePacket")){
            long owner=((Number)invoke(packet,"requesterId")).longValue();
            int slot=((Number)invoke(packet,"requestIndex")).intValue();
            return switch(String.valueOf(invoke(packet,"updateType"))){
                case "STATE"->state(owner,slot,(Boolean)invoke(packet,"state"));
                case "NUMBERS"->numbers(owner,slot,((Number)invoke(packet,"amount")).longValue(),((Number)invoke(packet,"batch")).longValue());
                default->false;
            };
        }
        return false;
    }
}
