package com.salts_inventory_update.compat.create;

import static com.salts_inventory_update.compat.create.CreateNativeAccess.*;
import java.util.*;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class CreateStockClose {
    private static final Map<Object,String> STOCK_CLOSES = new WeakHashMap<>();
    private CreateStockClose() {}
    static void closeStock(com.salts_inventory_update.api.client.desktop.DesktopWindowContext<AbstractContainerMenu,?> c){
        var screen=screen(c.model());
        if(!(field(screen,"addressBox") instanceof EditBox address)
            ||!(field(screen,"hiddenCategories") instanceof Set<?> hidden)
            ||!(field(c.model(),"contentHolder") instanceof net.minecraft.world.level.block.entity.BlockEntity owner))return;
        var indices=new ArrayList<Integer>();for(Object value:hidden){
            if(!(value instanceof Integer index))throw new IllegalStateException("Unsupported native category index");indices.add(index);
        }
        Collections.sort(indices);
        var buffer=new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try{
            buffer.writeBlockPos(owner.getBlockPos());buffer.writeUtf(address.getValue(),32767);buffer.writeVarInt(indices.size());
            for(int index:indices)buffer.writeVarInt(index);
            byte[] data=new byte[buffer.readableBytes()];buffer.readBytes(data);
            String value=Base64.getEncoder().encodeToString(data);
            if(value.length()>32767)throw new IllegalArgumentException("Native stock settings exceed text limit");
            STOCK_CLOSES.put(screen,value);
        }finally{buffer.release();}
    }
    public static void flushStockClose(Object screen){
        String value=STOCK_CLOSES.get(screen);if(value==null)return;
        var connection=net.minecraft.client.Minecraft.getInstance().getConnection();
        if(connection!=null)connection.send(new net.minecraft.network.protocol.game.ServerboundRenameItemPacket(value));
    }
    public static boolean suppressStockClose(Object screen){return STOCK_CLOSES.containsKey(screen);}
    public static void finishStockClose(Object screen){STOCK_CLOSES.remove(screen);}
}
