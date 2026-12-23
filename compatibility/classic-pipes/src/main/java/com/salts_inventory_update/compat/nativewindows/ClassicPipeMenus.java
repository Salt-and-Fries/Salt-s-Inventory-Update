package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import jagm.classicpipes.inventory.menu.FilterMenu;
import jagm.classicpipes.inventory.menu.FilterSlot;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Pipe filters store sample items, never real transferable inventory. */
public final class ClassicPipeMenus {
    static final String MOD = "classicpipes";
    static final List<String> EDITORS = List.of("diamond_pipe", "diamond_fluid_pipe", "advanced_copper_pipe",
            "advanced_copper_fluid_pipe", "routing_pipe", "provider_pipe", "stocking_pipe", "matching_pipe",
            "storage_pipe", "recipe_pipe", "request");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    private static final DesktopMenuBindings.SlotAccess SLOTS = new DesktopMenuBindings.SlotAccess() {
        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
        @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) { return slot instanceof FilterSlot; }
    };
    private static final DesktopServerWindowHandler<AbstractContainerMenu, Void> FILTERS = new DesktopServerWindowHandler<>() {
        @Override public boolean usesNativeOpening() { return true; }
        @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
            return menu instanceof FilterMenu;
        }
    };

    private ClassicPipeMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() { CompatibilityRegistrations.register(MOD, ClassicPipeMenus::bind); }

    static boolean filter(String name) {
        return !name.equals("storage_pipe") && !name.equals("matching_pipe") && !name.equals("request");
    }

    private static synchronized void bind() {
        for (String name : EDITORS) {
            var type = NativeMenuSupport.type(MOD + ":" + name);
            if (type == null || !INSTALLED.add(type)) continue;
            boolean fluid = name.endsWith("_fluid_pipe");
            DesktopMenuBindings.register(type, SLOTS, !fluid);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            if (filter(name)) {
                DesktopServerApi.registerWindow(type, FILTERS);
                ClassicPipeMessages.SAMPLE.accept(type);
            }
            if (!fluid && !name.equals("request") && !name.equals("recipe_pipe"))
                ClassicPipeMessages.MATCH.accept(type);
            switch (name) {
                case "routing_pipe" -> ClassicPipeMessages.DEFAULT.accept(type);
                case "stocking_pipe" -> ClassicPipeMessages.STOCK.accept(type);
                case "provider_pipe" -> ClassicPipeMessages.LEAVE.accept(type);
                case "storage_pipe" -> {
                    ClassicPipeMessages.DEFAULT.accept(type);
                    ClassicPipeMessages.LEAVE.accept(type);
                }
                case "recipe_pipe" -> {
                    ClassicPipeMessages.BLOCKING.accept(type);
                    ClassicPipeMessages.DIRECTION.accept(type);
                    ClassicPipeMessages.TRANSFER.accept(type);
                }
                case "request" -> {
                    DesktopServerApi.registerWindow(type, new ClassicPipeNetwork());
                    ClassicPipeMessages.SORT.accept(type);
                    ClassicPipeMessages.REQUEST.accept(type);
                }
            }
        }
    }
}
