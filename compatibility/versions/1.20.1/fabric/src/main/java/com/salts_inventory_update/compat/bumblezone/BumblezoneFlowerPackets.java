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
    private static final MenuUpdates<AbstractContainerMenu, Object> UPDATES =
        new MenuUpdates<>(MenuUpdates.Mode.LATEST, BumblezoneFlowerPackets::apply);
    private static final Map<AbstractContainerMenu,Map<ResourceLocation,Object>> LISTS=new WeakHashMap<>();
    private BumblezoneFlowerPackets() { }
    static void tick(Minecraft client) {
        UPDATES.tick(client.player, System.nanoTime());
    }

    static void open(AbstractContainerMenu menu) {
        UPDATES.open(Minecraft.getInstance().player, menu.containerId, menu, System.nanoTime());
    }

    static void close(AbstractContainerMenu menu) {
        UPDATES.close(menu.containerId, view -> view == menu);
        LISTS.remove(menu);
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
    private static void apply(AbstractContainerMenu menu,Object packet) {
        try {
            var map=new HashMap<ResourceLocation,Object>();
            for(var skeleton:(List<?>)packet.getClass().getMethod("enchantmentSkeletons").invoke(packet)) {
                var t=skeleton.getClass();map.put(ResourceIds.of((String)t.getField("namespace").get(skeleton),(String)t.getField("path").get(skeleton)),skeleton);
            }
            LISTS.put(menu,map);
            var selected=(ResourceLocation)packet.getClass().getMethod("selectedResourceLocation").invoke(packet);
            if(selected.equals(ResourceIds.of("minecraft","empty"))||!map.containsKey(selected))selected=map.keySet().stream().findFirst().orElse(null);
            menu.getClass().getField("selectedEnchantment").set(menu,selected);restore(menu);
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Bumblezone enchantment contents",failure);}
    }
    static void restore(AbstractContainerMenu menu) {
        var list=LISTS.get(menu);if(list==null)return;
        try {
            var screen=Class.forName("com.telepathicgrunt.the_bumblezone.client.screens.CrystallineFlowerScreen");
            screen.getField("enchantmentsAvailable").set(null,list);
            screen.getMethod("SortAndAssignAvailableEnchants").invoke(null);
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Bumblezone enchantment viewport",failure);}
    }
}
