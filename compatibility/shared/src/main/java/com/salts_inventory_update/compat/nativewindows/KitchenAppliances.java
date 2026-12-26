package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Cooking for Blockheads machines and the ordinary grids behind its colored blocks. */
public enum KitchenAppliances {
    COUNTER("counter", "CounterMenu"),
    FRIDGE("fridge", "FridgeMenu"),
    FRUIT_BASKET("fruit_basket", "FruitBasketMenu"),
    SPICE_RACK("spice_rack", "SpiceRackMenu"),
    OVEN("oven", "OvenMenu"),
    COOKIE_JAR("cookie_jar", "CookieJarMenu"),
    CHICKEN_SINK("chicken_sink", "ChickenSinkMenu");

    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    static final String MOD = "cookingforblockheads";
    static final String BOARD = MOD + ":cutting_board";
    static final List<String> BOOKS = List.of(MOD + ":cooking_table", MOD + ":recipe_book",
            MOD + ":crafting_book", MOD + ":no_filter_book");
    final String menu;
    private final String owner;

    KitchenAppliances(String id, String owner) {
        this.menu = MOD + ":" + id;
        this.owner = "net.blay09.mods.cookingforblockheads.menu." + owner;
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(MOD, KitchenAppliances::install));
    }

    static synchronized void installBooks(boolean tablePosition, boolean bookData,
                                         Consumer<MenuType<AbstractContainerMenu>> channels) {
        for (String name : BOOKS) {
            var type = NativeMenuSupport.type(name);
            if (type == null || !INSTALLED.add(type)) continue;
            boolean openingData = name.endsWith(":cooking_table") ? tablePosition : bookData;
            NativeMenuSupport.bindNative(type, openingData, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                    return slot.index >= 0 && slot.index < 21;
                }
            }, null);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            channels.accept(type);
        }
    }

    static synchronized void install() {
        var board = NativeMenuSupport.type(BOARD);
        if (board != null && INSTALLED.add(board)) {
            NativeMenuSupport.bindNative(board, true);
            DesktopMenuBindings.registerStorage(board, (menu, slot) -> false);
        }
        for (var appliance : values()) {
            var type = NativeMenuSupport.type(appliance.menu);
            if (type == null || !INSTALLED.add(type)) continue;
            // Balm opens the newer sink and jar with Unit, whose encoding is zero bytes.
            boolean position = appliance != CHICKEN_SINK && appliance != COOKIE_JAR;
            NativeMenuSupport.bindNative(type, position);
            if (appliance == OVEN) DesktopServerApi.registerWindow(type, new OvenPower());
            // The oven and chicken sink have non-interchangeable ingredient, tool or output roles.
            boolean sortable = appliance != OVEN && appliance != CHICKEN_SINK;
            DesktopMenuBindings.registerStorage(type, (menu, slot) ->
                    sortable && menu.getClass().getName().equals(appliance.owner) && !(slot.container instanceof Inventory));
        }
    }
}
