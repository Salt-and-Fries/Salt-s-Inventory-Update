package com.salts_inventory_update.compat.inmis;
import com.salts_inventory_update.compat.GameRegistries;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.entity.player.Inventory;
/** Even the three-slot Baby Backpack is storage, without classifying machine inputs as storage. */
public final class InmisIntegration {
    private InmisIntegration(){}
    public static void initializeCommon(){
        if(DesktopEnvironment.isModLoaded("inmis"))DesktopEnvironment.onServerStarting(server->register());
    }
    public static void register(){
        var id=ResourceIds.of("inmis","backpack");
        if(GameRegistries.MENU.containsKey(id))DesktopEnvironment.registerIntegration("inmis",()->
            DesktopMenuBindings.registerStorage(GameRegistries.MENU.get(id),(menu,slot)->!(slot.container instanceof Inventory)));
    }
}
