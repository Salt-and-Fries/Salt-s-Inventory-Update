package com.salts_inventory_update.compat.bumblezone;

import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.client.MenuUpdates;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Routes the upstream list update to its actual hosted menu, including the
 * constructor's update which can arrive just before the desktop open packet. */
public final class BumblezoneFlowerPackets {
    record View(AbstractContainerMenu menu, FlowerCatalog catalog) { }

    private static final MenuUpdates<View, Object> UPDATES =
        new MenuUpdates<>(MenuUpdates.Mode.LATEST, BumblezoneFlowerPackets::apply);
    private BumblezoneFlowerPackets() { }
    static void tick(Minecraft client) {
        UPDATES.tick(client.player, System.nanoTime());
    }

    static void open(View view) {
        UPDATES.open(Minecraft.getInstance().player, view.menu().containerId, view, System.nanoTime());
    }

    static void close(View view) {
        UPDATES.close(view.menu().containerId, current -> current == view);
    }

    /** Called on the client thread by the original packet's scheduled handler. */
    public static boolean receive(Object packet) {
        try {
            int id=(Integer)packet.getClass().getMethod("containerId").invoke(packet);
            var player=Minecraft.getInstance().player;if(player==null)return false;
            // Leave an ordinary native menu completely in its upstream handler.
            if(player.containerMenu.containerId==id&&player.containerMenu.getClass().getName().endsWith(".CrystallineFlowerMenu"))return false;
            return UPDATES.receive(player, id, packet, System.nanoTime());
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Bumblezone enchantment update",failure);}
    }
    private static void apply(View view, Object packet) {
        try {
            var map=new HashMap<ResourceLocation,Object>();
            for(var skeleton:(List<?>)packet.getClass().getMethod("enchantmentSkeletons").invoke(packet)) {
                var t=skeleton.getClass();map.put(ResourceIds.of((String)t.getField("namespace").get(skeleton),(String)t.getField("path").get(skeleton)),skeleton);
            }
            var selected=(ResourceLocation)packet.getClass().getMethod("selectedResourceLocation").invoke(packet);
            if(selected.equals(ResourceIds.of("minecraft","empty"))) selected = null;
            view.catalog().update(map, selected);
            view.menu().getClass().getField("selectedEnchantment").set(view.menu(), selected);
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Bumblezone enchantment contents",failure);}
    }
}
