package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Framework's original switch and withdrawal packets assume the player's one vanilla menu.
 * Invoke the same menu/block actions only on an authorized, still-reachable desktop session. */
enum FurnitureAppliance {
    GENERATOR("electricity_generator", "ElectricityGenerator"),
    FREEZER("freezer", "Freezer"),
    MICROWAVE("microwave", "Microwave"),
    STOVE("stove", "Stove"),
    RECYCLER("recycle_bin", "RecycleBin");

    static final String MOD = "refurbished_furniture";
    static final String ROOT = "com.mrcrayfish.furniture.refurbished.";
    static final byte TOGGLE = 0, WITHDRAW = 1;
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();
    final String id;
    private final String name;

    FurnitureAppliance(String id, String name) {
        this.id = MOD + ":" + id;
        this.name = name;
    }

    boolean hasRecipes() {
        return this == STOVE || this == MICROWAVE || this == FREEZER;
    }

    boolean screen(String type) {
        return type.equals(ROOT + "client.gui.screen." + (this == RECYCLER ? "RecyclingBin" : name) + "Screen")
            || hasRecipes() && type.equals(ROOT + "client.screen.Fabric" + name + "Screen");
    }

    static synchronized void bind(BiConsumer<MenuType<AbstractContainerMenu>,
                                            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>> register) {
        for (var appliance : values()) {
            var type = NativeMenuSupport.type(appliance.id);
            if (type != null && REGISTERED.add(type)) register.accept(type, appliance::receive);
        }
    }

    private void receive(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        var player = context.player();
        var data = context.data();
        var type = menu.getClass().getName();
        if (data.length != 1 || !context.visible() || player.isSpectator() || !menu.stillValid(player)
                || context.sessionId() != menu.containerId
                || !(type.equals(ROOT + "inventory." + name + "Menu")
                     || hasRecipes() && type.equals(ROOT + "inventory.Fabric" + name + "Menu"))) return;

        if (data[0] == TOGGLE) {
            ForeignMenuAccess.invoke(menu, "toggle");
        } else if (this == RECYCLER && data[0] == WITHDRAW) {
            var bin = ForeignMenuAccess.invoke(menu, "getContainer");
            // Forge 1.20.1 wraps the same bin in a capability-providing subclass.
            if (!isRecycleBin(bin)) return;
            ForeignMenuAccess.invoke(bin, "withdrawExperience", new Class<?>[]{ServerPlayer.class}, player);
        } else return;
        context.broadcastChanges();
    }

    private static boolean isRecycleBin(Object container) {
        for (Class<?> type = container.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals(ROOT + "blockentity.RecycleBinBlockEntity")) return true;
        }
        return false;
    }
}
