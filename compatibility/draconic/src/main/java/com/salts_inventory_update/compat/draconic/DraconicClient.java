package com.salts_inventory_update.compat.draconic;

import com.brandon3055.draconicevolution.client.gui.DisenchanterGui;
import com.brandon3055.draconicevolution.client.gui.EnergyTransfuserGui;
import com.brandon3055.draconicevolution.client.gui.EntityDetectorGui;
import com.brandon3055.draconicevolution.client.gui.FlowGateGui;
import com.brandon3055.draconicevolution.client.gui.GrinderGui;
import com.brandon3055.draconicevolution.client.gui.FusionCraftingCoreGui;
import com.brandon3055.draconicevolution.client.gui.GeneratorGui;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.brandon3055.draconicevolution.inventory.DraconiumChestMenu;
import com.brandon3055.draconicevolution.inventory.EnergyCoreMenu;
import com.brandon3055.draconicevolution.inventory.EntityDetectorMenu;
import com.brandon3055.draconicevolution.inventory.FlowGateMenu;
import com.brandon3055.draconicevolution.inventory.GrinderMenu;
import com.brandon3055.draconicevolution.inventory.FusionCraftingCoreMenu;
import com.brandon3055.draconicevolution.inventory.GeneratorMenu;
import com.brandon3055.draconicevolution.inventory.ReactorMenu;
import com.brandon3055.draconicevolution.inventory.TransfuserMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class DraconicClient {
    private DraconicClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> {
            DraconicMachines.register();
            DesktopEnvironment.registerIntegration(DraconicMachines.MOD, () -> {
                install(DraconicMachines.REACTOR, 222, (menu, player, title) -> new DraconicWindow<>(
                        (ReactorMenu) menu, player, title, new ReactorView()));
                install(DraconicMachines.ENERGY, 117, (menu, player, title) -> new SliderWindow<>(
                        (EnergyCoreMenu) menu, player, title, new EnergyCorePalette()));
                install(DraconicMachines.CHEST, 268, (menu, player, title) -> new SliderWindow<>(
                        (DraconiumChestMenu) menu, player, title, new DraconiumView()));
                install(DraconicMachines.DETECTOR, 177, (menu, player, title) -> new DraconicWindow<>(
                        (EntityDetectorMenu) menu, player, title, new EntityDetectorGui()));
                install(DraconicMachines.GRINDER, 104, (menu, player, title) -> new DraconicWindow<>(
                        (GrinderMenu) menu, player, title, new GrinderGui()));
                install(DraconicMachines.FLOW_GATE, 84, (menu, player, title) -> new DraconicWindow<>(
                        (FlowGateMenu) menu, player, title, new FlowGateGui()));
                install(DraconicMachines.FUSION, 129, (menu, player, title) -> new DraconicWindow<>(
                        (FusionCraftingCoreMenu) menu, player, title, new FusionCraftingCoreGui()));
                install(DraconicMachines.GENERATOR, 84, (menu, player, title) -> new DraconicWindow<>(
                        (GeneratorMenu) menu, player, title, new GeneratorGui()));
                install(DraconicMachines.TRANSFUSER, 122, (menu, player, title) -> new DraconicWindow<>(
                        (TransfuserMenu) menu, player, title, new EnergyTransfuserGui()));
                install(DraconicMachines.DISENCHANTER, 87, (menu, player, title) -> new DraconicWindow<>(
                        (DisenchanterMenu) menu, player, title, new DisenchanterGui()));
            });
        });
    }

    private static void install(String key, int height, DesktopClientApi.NativeScreenFactory<AbstractContainerMenu> create) {
        var type = NativeMenuSupport.type(key);
        if (type == null) return;
        DesktopClientApi.registerNativeScreen(type, create);
        NativeWindowPolish.installTemplate(DraconicMachines.MOD, key, () -> new Panel(height));
    }

    private record Panel(int height) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context instanceof DesktopNativeContext<?, ?> owner && context.model() instanceof NativeCraftingOwner target)
                target.siu$recipeOwner(owner);
        }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof NativeCraftingOwner target)
                target.siu$recipeOwner(null);
        }

        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                            net.minecraft.resources.ResourceLocation channel, byte[] data) {
            if (channel.equals(DraconicMachines.REACTOR_CONTROL) && context.model() instanceof ReactorMenu menu)
                ReactorControls.received(menu, data);
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            var image = context.nativeView().imageBounds();
            if (context.model() instanceof ReactorMenu reactor) return ReactorView.layout(reactor);
            if (context.model() instanceof DraconicExpansion panel && panel.siu$expanded()) {
                if (panel instanceof EnergyCoreMenu)
                    return DesktopNativeLayout.builder().keep("palette", EnergyCorePalette.BOUNDS, 0, 0).build();
                return DesktopNativeLayout.builder().keep("filter", image, 0, 0)
                        .keep("collapse", new DesktopWindowBounds((image.width() - 140) / 2, image.height() + 1, 140, 14),
                                (image.width() - 140) / 2, image.height() + 1).build();
            }
            if (context.model() instanceof DraconiumChestMenu)
                return DesktopNativeLayout.builder().keep("machine", image, 0, 0).build();
            if (context.model() instanceof GrinderMenu) return grinder();
            return DesktopNativeLayout.builder()
                    .keep("machine", new DesktopWindowBounds(0, 0, image.width(), height), 0, 0)
                    .keep("rim", new DesktopWindowBounds(0, image.height() - 4, image.width(), 4), 0, height)
                    .build();
        }

        private DesktopNativeLayout grinder() {
            // Preserve all six full-size control rows in two columns, the
            // original backing art and the attached external weapon slot.
            return DesktopNativeLayout.builder()
                    .keep("machine", new DesktopWindowBounds(0, 0, 270, height), 0, 0)
                    .keep("left", new DesktopWindowBounds(0, 104, 4, 46), 0, height)
                    .keep("margin", new DesktopWindowBounds(99, 104, 38, 46), 4, height)
                    .keep("area", new DesktopWindowBounds(4, 104, 94, 46), 42, height)
                    .keep("experience", new DesktopWindowBounds(4, 150, 94, 46), 136, height)
                    .keep("right", new DesktopWindowBounds(230, 104, 40, 46), 230, height)
                    .keep("rim", new DesktopWindowBounds(0, 196, 270, 4), 0, height + 46)
                    .exterior("weapon", new DesktopWindowBounds(-22, 174, 22, 23), -22, height + 40)
                    .build();
        }
    }
}
