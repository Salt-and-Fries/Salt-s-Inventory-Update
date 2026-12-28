package com.salts_inventory_update.compat.create;

import com.salts_inventory_update.compat.GameRegistries;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.api.server.desktop.*;
import com.salts_inventory_update.compat.nativewindows.CreateMenuHost;
import net.minecraft.core.BlockPos;
import io.netty.buffer.Unpooled;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Routes original, explicitly allowed native messages through their own receiver.
 * The desktop transport supplies the owning player/session; upstream still decodes,
 * validates permissions, and performs the action. No native packet is fabricated. */
public final class CreatePackets {
    private CreatePackets() { }
    static <T extends AbstractContainerMenu> void register(MenuType<T> type,String menu) {
        if (menu.equals("create_enchantment_industry:enchanting_guide_for_blaze")) {
            registerGuide(type);
            return;
        }
        if(menu.startsWith("createbigcannons:")) {
            DesktopServerApi.registerNativePayload(type,ResourceIds.of("createbigcannons","network"),c->{
                final Object packet;
                try {packet=decodeCannon(c.data());}
                catch(ReflectiveOperationException|RuntimeException failure){c.reject("Invalid native cannon configuration");return;}
                if(packet==null){c.reject("This cannon packet does not belong to the open container");return;}
                DesktopSessions.withSessionTransition(c.player(),c.sessionId(),()->{
                    try {
                        // CBC's outer wrapper unconditionally queues another server
                        // task. Invoke the original decoded RootPacket in this
                        // authenticated scope so it sees its own containerMenu.
                        packet.getClass().getMethod("handle",java.util.concurrent.Executor.class,net.minecraft.network.PacketListener.class,net.minecraft.server.level.ServerPlayer.class)
                            .invoke(packet,(java.util.concurrent.Executor)Runnable::run,c.player().connection,c.player());
                    }catch(ReflectiveOperationException failure){throw new IllegalStateException("Native cannon configuration handler",failure);}
                });c.broadcastChanges();
            });
            return;
        }
        if(menu.equals("railways:mounted_toolbox"))
            register(type,ResourceIds.of("railways","c2s"),false,data->{
                var b=buffer(data);try {int id=b.readVarInt();return id==0||id==1;}finally{b.release();}
            });
        Set<String> allowed=switch(menu) {
            case "create:toolbox","railways:mounted_toolbox"->Set.of("TOOLBOX_DISPOSE_ALL","TOOLBOX_EQUIP");
            case "create:schematicannon"->Set.of("CONFIGURE_SCHEMATICANNON");
            case "create:schematic_table"->Set.of("UPLOAD_SCHEMATIC","SYNC_SCHEMATIC");
            case "create:crafting_blueprint"->Set.of("CLEAR_CONTAINER","SUBMIT_GHOST_ITEM","BLUEPRINT_COMPLETE_RECIPE");
            case "create:filter","create:attribute_filter"->Set.of("CLEAR_CONTAINER","CONFIGURE_FILTER","SUBMIT_GHOST_ITEM");
            case "create:package_filter"->Set.of("CLEAR_CONTAINER","CONFIGURE_FILTER");
            case "create:linked_controller"->Set.of("CLEAR_CONTAINER","SUBMIT_GHOST_ITEM");
            case "create:schedule"->Set.of("CONFIGURE_SCHEDULE","SUBMIT_GHOST_ITEM");
            case "create:package_port"->Set.of("PACKAGE_PORT_CONFIGURATION");
            case "create:redstone_requester"->Set.of("CONFIGURE_REDSTONE_REQUESTER","SUBMIT_GHOST_ITEM");
            case "create:stock_keeper_category"->Set.of("CONFIGURE_STOCK_KEEPER_CATEGORIES","SUBMIT_GHOST_ITEM","REFUND_STOCK_KEEPER_CATEGORY");
            case "create:stock_keeper_request"->Set.of("LOGISTICS_STOCK_REQUEST","LOGISTICS_PACKAGE_REQUEST","REFUND_STOCK_KEEPER_CATEGORY","LOCK_STOCK_KEEPER","STOCK_KEEPER_HIDE_CATEGORY");
            case "create:factory_panel_set_item"->Set.of("SUBMIT_GHOST_ITEM");
            default->Set.of();
        };
        // This legacy channel multiplexes text, clear, stock polling and order packets.
        // Preserve each action rather than coalescing different packet IDs together.
        boolean ordered = menu.equals("create:package_filter") || menu.equals("create:stock_keeper_request");
        if(!allowed.isEmpty())register(type,ResourceIds.of("create","main"),ordered,data->{
            var b=buffer(data);try {
                int id=b.readVarInt();Object[] packets=Class.forName("com.simibubi.create.AllPackets").getEnumConstants();
                return id>=0&&id<packets.length&&allowed.contains(((Enum<?>)packets[id]).name());
            }finally{b.release();}
        });
    }
    // Both views close through the same Forge channel. Bind the original edit to
    // this session's ghost book and to the exact item or machine which opened it.
    private static <T extends AbstractContainerMenu> void registerGuide(MenuType<T> type) {
        var channel=ResourceIds.of("create_enchantment_industry","main");
        DesktopServerApi.registerNativePayload(type,channel,c->{
            var b=buffer(c.data());
            try {
                var menu=c.menu();
                var pos=CreateOwners.enchanter(menu);
                int action=b.readVarInt();
                int selection=b.readInt();
                var target=b.readItem();
                // The menu's presentation list can still contain the constructor's
                // placeholder on a reopened machine. Use the authoritative book.
                int choices=Math.max(1,net.minecraft.world.item.enchantment.EnchantmentHelper
                        .getEnchantments(menu.getSlot(36).getItem()).size());
                boolean owner=pos==null
                        ? action==0 && net.minecraft.world.item.ItemStack.isSameItemSameTags(
                                c.player().getMainHandItem(), CreateOwners.item(menu))
                        : action==1 && pos.equals(b.readBlockPos());
                if (!owner || b.isReadable() || selection<0 || selection>=choices
                        || !net.minecraft.world.item.ItemStack.matches(target,menu.getSlot(36).getItem())) {
                    c.reject("Guide edit does not match this enchanter or book");
                    return;
                }
            } catch (RuntimeException invalid) {
                c.reject("Invalid enchantment guide data");
                return;
            } finally { b.release(); }
            receive(c,channel);
            c.broadcastChanges();
        });
    }
    private static void receive(DesktopServerPayloadContext<?> c,ResourceLocation channel) {
        DesktopSessions.withSessionTransition(c.player(),c.sessionId(),()->{
            var data=buffer(c.data());
            try { c.player().connection.handleCustomPayload(new ServerboundCustomPayloadPacket(channel,data)); }
            finally { if (data.refCnt()>0) data.release(); }
        });
    }
    private static FriendlyByteBuf buffer(byte[] data){return new FriendlyByteBuf(Unpooled.wrappedBuffer(data));}
    private static Object decodeCannon(byte[] data) throws ReflectiveOperationException {
        var b=buffer(data);try {
            if(b.readVarInt()!=0)return null; // Original Fabric/Forge server wrapper.
            int rootId=b.readVarInt();
            Object packet=Class.forName("rbasamoyai.createbigcannons.network.CBCRootNetwork")
                .getMethod("constructPacket",FriendlyByteBuf.class,int.class).invoke(null,b,rootId);
            return packet.getClass().getName().equals("rbasamoyai.createbigcannons.network.ServerboundSetContainerValuePacket")&&!b.isReadable()?packet:null;
        }finally{b.release();}
    }
    @FunctionalInterface private interface Check {boolean accepts(byte[] data) throws ReflectiveOperationException;}
    private static <T extends AbstractContainerMenu> void register(MenuType<T> type,ResourceLocation channel,boolean ordered,Check check) {
        DesktopServerPayloadHandler<T> handler = c -> {
            try {
                if(!check.accepts(c.data())){c.reject("This native action does not belong to this Create window");return;}
            }catch(ReflectiveOperationException|RuntimeException failure){
                c.reject("Invalid or unsupported native Create message");return;
            }
            BlockPos requester = null;
            if (type == GameRegistries.MENU.get(ResourceIds.of("create", "redstone_requester"))) {
                var bytes = buffer(c.data());
                try {
                    int id = bytes.readVarInt();
                    Object[] packets = Class.forName("com.simibubi.create.AllPackets").getEnumConstants();
                    if (((Enum<?>) packets[id]).name().equals("CONFIGURE_REDSTONE_REQUESTER"))
                        requester = bytes.readBlockPos();
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException(failure);
                } finally { bytes.release(); }
            }
            if (requester != null) {
                byte[] data = c.data().clone();
                if (!((CreateMenuHost) c.menu()).salts$finishRequester(requester, server -> {
                    var b = buffer(data);
                    try { server.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(channel, b)); }
                    finally { if (b.refCnt() > 0) b.release(); }
                })) {
                    c.reject("Requester edit does not match the open block");
                    return;
                }
            } else receive(c,channel);
            c.broadcastChanges();
        };
        if (ordered) handler = (DesktopServerPayloadHandler.Ordered<T>) handler::handle;
        DesktopServerApi.registerNativePayload(type, channel, handler);
    }
}
