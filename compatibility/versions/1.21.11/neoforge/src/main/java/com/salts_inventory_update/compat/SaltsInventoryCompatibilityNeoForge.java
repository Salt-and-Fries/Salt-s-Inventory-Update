package com.salts_inventory_update.compat;
import com.salts_inventory_update.compat.nativewindows.EquipmentMenus;
import com.salts_inventory_update.compat.nativewindows.WrappedInventorySlots;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
@Mod("salts_inventory_compat")
public final class SaltsInventoryCompatibilityNeoForge {
    public SaltsInventoryCompatibilityNeoForge(IEventBus bus) {
        com.salts_inventory_update.compat.platform.LoaderMenus.initialize(bus);
        CompatibilityBootstrap.initializeCommon();
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("aquaculture")) {
                // This version's ResourceHandlerSlot hides the handler index and reports zero.
                // The box contains the rod at 0 and grid at 1–16. Menu slots 1–4 belong to the rod.
                EquipmentMenus.TACKLE.bind(new WrappedInventorySlots(
                        slot -> slot instanceof ResourceHandlerSlot wrapped ? wrapped.getResourceHandler() : slot.container,
                        slot -> slot instanceof ResourceHandlerSlot && slot.index >= 5
                                ? slot.index - 4 : slot.getContainerSlot()));
            }
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("routers")) {
                CompatibilityRegistrations.register("routers", com.salts_inventory_update.compat.fieldnet.BblMenus::bind);
            }
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("mffs")) {
                CompatibilityRegistrations.register("mffs", () ->
                        com.salts_inventory_update.compat.fieldnet.FieldMenus.bind(new WrappedInventorySlots(slot -> slot.container)));
            }
        }));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(CompatibilityBootstrap::initializeClient));
        com.salts_inventory_update.compat.sophisticated.SophisticatedCompatBootstrap.initialize(bus);
        com.salts_inventory_update.compat.curios.CuriosCompatBootstrap.initialize(bus);
    }
}
