package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import net.minecraft.world.entity.player.Inventory;

/** Cooking for Blockheads machines and the ordinary grids behind its colored blocks. */
public enum KitchenAppliances {
    COUNTER("counter", "CounterMenu"),
    FRIDGE("fridge", "FridgeMenu"),
    FRUIT_BASKET("fruit_basket", "FruitBasketMenu"),
    SPICE_RACK("spice_rack", "SpiceRackMenu"),
    OVEN("oven", "OvenMenu"),
    COOKIE_JAR("cookie_jar", "CookieJarMenu"),
    CHICKEN_SINK("chicken_sink", "ChickenSinkMenu");

    static final String MOD = "cookingforblockheads";
    final String menu;
    private final String owner;

    KitchenAppliances(String id, String owner) {
        this.menu = MOD + ":" + id;
        this.owner = "net.blay09.mods.cookingforblockheads.menu." + owner;
    }

    public static void initializeCommon() {
        for (var appliance : values()) {
            var type = NativeMenuSupport.type(appliance.menu);
            if (type == null) continue;
            // Balm opens the newer sink and jar with Unit, whose encoding is zero bytes.
            boolean position = appliance != CHICKEN_SINK && appliance != COOKIE_JAR;
            NativeMenuSupport.support(type, appliance.owner, position);
            // The oven and chicken sink have non-interchangeable ingredient, tool or output roles.
            boolean sortable = appliance != OVEN && appliance != CHICKEN_SINK;
            DesktopMenuBindings.registerStorage(type, (menu, slot) ->
                    sortable && !(slot.container instanceof Inventory));
        }
    }
}
