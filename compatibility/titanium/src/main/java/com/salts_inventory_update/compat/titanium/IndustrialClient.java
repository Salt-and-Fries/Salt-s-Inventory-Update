package com.salts_inventory_update.compat.titanium;

import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import java.util.Set;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class IndustrialClient {
    private IndustrialClient() {}

    public static void initializeClient() {
        for (var id : TitaniumWindows.TRANSPORT)
            NativeWindowPolish.installTemplate("industrialforegoing", id, TransportWindow::new);
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("industrialforegoing", () -> {
            var type = TitaniumWindows.installIndustrial();
            if (type != null) DesktopClientApi.registerNativeMatcher(TitaniumIds.INDUSTRIAL, 95, Set.of(type),
                    lookup -> TitaniumWindows.owns(lookup.menu()), lookup -> {
                        var stack = TitaniumWindows.infinity(lookup.menu());
                        if (!stack.isEmpty()) return new Fixed(IndustrialLayout.infinity(TitaniumWindows.backpack(stack)));
                        var owner = ((BasicAddonContainer) lookup.menu()).getProvider();
                        if (owner.getClass().getName().equals(TitaniumWindows.PLACED_BAG))
                            return new Fixed(IndustrialLayout.infinity(true));
                        if (owner.getClass().getName().equals(TitaniumWindows.CONTROLLER))
                            return new Fixed(IndustrialLayout.blackHoleController(client.font.width(lookup.title())));
                        return new Machine();
                    });
        }));
    }

    private record Fixed(DesktopNativeLayout layout) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return layout;
        }
    }

    private static final class Machine implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        private DesktopNativeLayout main;
        private DesktopNativeLayout sides;

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            if (main == null) {
                var view = context.nativeView();
                boolean augments = IndustrialLayout.augments(view);
                boolean containers = IndustrialLayout.containers(view);
                boolean donation = IndustrialVersion.donation();
                var owner = ((BasicAddonContainer) context.model()).getProvider();
                boolean help = IndustrialVersion.ENCHANTMENT_HELP && switch (owner.getClass().getName()) {
                    case "com.buuz135.industrial.block.misc.tile.EnchantmentApplicatorTile",
                         "com.buuz135.industrial.block.misc.tile.EnchantmentFactoryTile" -> true;
                    default -> false;
                };
                main = IndustrialLayout.machine(augments, containers, donation, false, help);
                sides = IndustrialLayout.machine(augments, containers, donation, true, help);
            }
            return ((BasicAddonContainer) context.model()).isDisabled() ? sides : main;
        }
    }
}
