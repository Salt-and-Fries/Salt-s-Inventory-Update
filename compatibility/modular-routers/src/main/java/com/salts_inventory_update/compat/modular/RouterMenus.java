package com.salts_inventory_update.compat.modular;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import me.desht.modularrouters.container.AbstractSmartFilterMenu;
import me.desht.modularrouters.container.FilterSlot;
import me.desht.modularrouters.container.ModuleMenu;
import me.desht.modularrouters.container.RouterMenu;
import me.desht.modularrouters.util.MFLocator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The router, its installed modules and nested smart filters share the same physical source. */
public final class RouterMenus {
    static final String ROUTER = "modularrouters:modular_router";
    static final List<String> MODULES = List.of(
            "modularrouters:module_basic", "modularrouters:module_activator", "modularrouters:module_breaker",
            "modularrouters:module_detector", "modularrouters:module_distributor", "modularrouters:module_extruder_2",
            "modularrouters:module_flinger", "modularrouters:module_fluid", "modularrouters:module_player",
            "modularrouters:module_vacuum", "modularrouters:moduleenergy_distributor",
            "mekanisticrouters:chemical_module", "mekanisticrouters:chemical_refill_module");
    static final List<String> FILTERS = List.of(
            "modularrouters:tag_filter", "modularrouters:mod_filter", "modularrouters:bulk_item_filter");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private RouterMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register("modularrouters", () -> {
            bind(ROUTER);
            MODULES.forEach(RouterMenus::bind);
            FILTERS.forEach(RouterMenus::bind);
        });
    }

    private static void bind(String id) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, true, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return slot instanceof FilterSlot;
            }
        }, null);
        // Upgrade, module and ghost slots have positional meaning.
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        RouterControls.bind(type, id);
    }

    static MFLocator locator(AbstractContainerMenu menu) {
        if (menu instanceof ModuleMenu module) return module.getLocator();
        return menu instanceof AbstractSmartFilterMenu filter ? filter.getLocator() : null;
    }

    public static BlockPos position(AbstractContainerMenu menu) {
        var router = menu instanceof RouterMenu parent ? parent.getRouter()
                : menu instanceof ModuleMenu module ? module.getRouter()
                : menu instanceof AbstractSmartFilterMenu filter ? filter.getRouter() : null;
        return router == null ? null : router.getBlockPos();
    }

    public static ItemStack source(AbstractContainerMenu menu, ServerPlayer owner) {
        var loc = locator(menu);
        if (loc == null || position(menu) != null) return ItemStack.EMPTY;
        var module = loc.getModuleStack(owner);
        return module.isEmpty() ? loc.getTargetItem(owner) : module;
    }
}
