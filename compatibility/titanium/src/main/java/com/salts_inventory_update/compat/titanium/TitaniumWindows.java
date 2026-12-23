package com.salts_inventory_update.compat.titanium;

import com.hrznstudio.titanium.block.tile.GeneratorTile;
import com.hrznstudio.titanium.block.tile.MachineTile;
import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.drawers.DrawerWindows;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Shared transport for Functional Storage and Industrial Foregoing. */
public final class TitaniumWindows {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private TitaniumWindows() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("industrialforegoing", TitaniumWindows::install));
    }

    static boolean machine(AbstractContainerMenu menu) {
        if (!(menu instanceof BasicAddonContainer addon) || menu.getClass() != BasicAddonContainer.class)
            return false;
        var provider = addon.getProvider();
        if (!(provider instanceof MachineTile<?> || provider instanceof GeneratorTile<?>)) return false;
        String name = provider.getClass().getName();
        return name.startsWith("com.buuz135.industrial.block.")
                || name.equals("com.buuz135.industrialforegoingsouls.block.tile.SoulLaserBaseBlockEntity");
    }

    public static synchronized MenuType<?> install() {
        var type = NativeMenuSupport.type("titanium:addon_container");
        if (type != null && BOUND.add(type)) {
            boolean drawers = DesktopEnvironment.isModLoaded("functionalstorage");
            boolean industrial = DesktopEnvironment.isModLoaded("industrialforegoing");
            DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

                // Neither a slotless reactor nor a lower fluid-container well
                // qualifies as a structural upper inventory. Allow only the
                // machine template to describe those exceptional layouts.
                @Override public boolean allowsNativeGeometry(AbstractContainerMenu menu) { return industrial && machine(menu); }
            }, false, null, null, new DesktopMenuBindings.GesturePolicy() {
                @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) {
                    return industrial && machine(menu) || drawers && DrawerWindows.owns(menu);
                }

                @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) {
                    return !useNativeQuickMove(menu);
                }
            });
        }
        return type;
    }
}
