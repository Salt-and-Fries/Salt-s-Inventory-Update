package com.salts_inventory_update.compat;

import com.salts_inventory_update.compat.nativewindows.CropGuide;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
@Mod("salts_inventory_compat")
public final class SaltsInventoryCompatibilityNeoForge {
    public SaltsInventoryCompatibilityNeoForge(IEventBus bus) {
        com.salts_inventory_update.compat.platform.LoaderMenus.initialize(bus);
        CompatibilityBootstrap.initializeCommon();
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            CompatibilityBootstrap.initializeClient();
            if (CropGuide.missingReader()) {
                NeoForge.EVENT_BUS.addListener((ItemTooltipEvent tooltip) ->
                        CropGuide.append(tooltip.getItemStack(), tooltip.getToolTip()));
            }
        }));
        com.salts_inventory_update.compat.sophisticated.SophisticatedCompatBootstrap.initialize(bus);
        com.salts_inventory_update.compat.curios.CuriosCompatBootstrap.initialize(bus);
    }
}
