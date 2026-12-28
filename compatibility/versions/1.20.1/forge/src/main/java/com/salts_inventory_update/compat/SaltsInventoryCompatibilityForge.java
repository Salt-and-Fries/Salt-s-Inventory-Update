package com.salts_inventory_update.compat;
import com.salts_inventory_update.compat.nativewindows.WrappedInventorySlots;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
@Mod("salts_inventory_compat")
public final class SaltsInventoryCompatibilityForge {
    public static final WrappedInventorySlots ITEM_SLOTS = new WrappedInventorySlots(slot -> {
        if (!(slot instanceof net.minecraftforge.items.SlotItemHandler wrapped)) return slot.container;
        var handler = wrapped.getItemHandler();
        return handler instanceof net.minecraftforge.items.wrapper.InvWrapper player ? player.getInv() : handler;
    });

    public SaltsInventoryCompatibilityForge(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        com.salts_inventory_update.compat.platform.LoaderMenus.initialize(bus);
        CompatibilityBootstrap.initializeCommon();
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            com.salts_inventory_update.compat.nativewindows.IronFurnaceMenus.install(ITEM_SLOTS);
            com.salts_inventory_update.compat.nativewindows.EquipmentMenus.install(ITEM_SLOTS);
            com.salts_inventory_update.compat.nativewindows.AgritechMenus.install(ITEM_SLOTS);
            net.minecraftforge.fml.ModList.get().getModContainerById("betterblockz").ifPresent(mod ->
                    com.salts_inventory_update.compat.betterblockz.BetterBlockVariants.install(mod.getModInfo().getVersion().toString()));
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("mffs")) {
                CompatibilityRegistrations.register("mffs", () ->
                        com.salts_inventory_update.compat.fieldnet.FieldMenus.bind(ITEM_SLOTS));
            }
        }));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            com.salts_inventory_update.compat.nativewindows.PylonSlots.bind(ITEM_SLOTS);
            com.salts_inventory_update.compat.nativewindows.InventoryManagerMenus.install(ITEM_SLOTS);
        }));
        // Mod presence is reliable after Forge completes mod construction.
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() ->
                CompatibilityBootstrap.initialize("ae2", "com.salts_inventory_update.compat.ae2.AE2Bootstrap", "initializeCommon")));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(CompatibilityBootstrap::initializeClient));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(
                com.salts_inventory_update.compat.corgi.CorgiWidgets::register));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(
                com.salts_inventory_update.compat.betterblockz.BetterBlockVariants::installClient));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() ->
                com.salts_inventory_update.compat.nativewindows.IronFurnaceWindow.install(false)));
        com.salts_inventory_update.compat.sophisticated.SophisticatedCompatBootstrap.initialize(bus);
        com.salts_inventory_update.compat.curios.CuriosCompatBootstrap.initialize(bus);
    }
}
