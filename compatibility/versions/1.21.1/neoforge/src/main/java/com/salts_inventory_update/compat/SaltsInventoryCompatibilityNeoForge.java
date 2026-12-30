package com.salts_inventory_update.compat;
import com.salts_inventory_update.compat.nativewindows.WrappedInventorySlots;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
@Mod("salts_inventory_compat")
public final class SaltsInventoryCompatibilityNeoForge {
    public static final WrappedInventorySlots ITEM_SLOTS = new WrappedInventorySlots(slot -> {
        if (!(slot instanceof net.neoforged.neoforge.items.SlotItemHandler wrapped)) return slot.container;
        var handler = wrapped.getItemHandler();
        return handler instanceof net.neoforged.neoforge.items.wrapper.InvWrapper player ? player.getInv() : handler;
    });

    public SaltsInventoryCompatibilityNeoForge(IEventBus bus) {
        com.salts_inventory_update.compat.platform.LoaderMenus.initialize(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.salts_inventory_update.compat.forge.ReviewedWolfOpening::opened);
        CompatibilityBootstrap.initializeCommon();
        com.salts_inventory_update.api.server.desktop.DesktopServerApi.registerLinkedAccess((player, pos) -> {
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),
                net.minecraft.core.Direction.UP, pos, false);
            var event = net.neoforged.neoforge.common.CommonHooks.onRightClickBlock(player,
                net.minecraft.world.InteractionHand.MAIN_HAND, pos, hit);
            return !event.isCanceled() && event.getUseBlock() != net.neoforged.neoforge.common.util.TriState.FALSE;
        });
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            com.salts_inventory_update.compat.nativewindows.IronFurnaceMenus.install(ITEM_SLOTS);
            com.salts_inventory_update.compat.nativewindows.EquipmentMenus.install(ITEM_SLOTS);
            com.salts_inventory_update.compat.nativewindows.AgritechMenus.install(ITEM_SLOTS);
            net.neoforged.fml.ModList.get().getModContainerById("relics")
                    .filter(mod -> mod.getModInfo().getVersion().toString().equals("0.12.14"))
                    .ifPresent(mod -> CompatibilityRegistrations.register("relics",
                            com.salts_inventory_update.compat.nativewindows.RelicRetention::bind));
            net.neoforged.fml.ModList.get().getModContainerById("betterblockz").ifPresent(mod ->
                    com.salts_inventory_update.compat.betterblockz.BetterBlockVariants.install(mod.getModInfo().getVersion().toString()));
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("routers")) {
                CompatibilityRegistrations.register("routers", com.salts_inventory_update.compat.fieldnet.BblMenus::bind);
            }
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("little_big_redstone")) {
                CompatibilityRegistrations.register("little_big_redstone", com.salts_inventory_update.compat.circuitry.LogicMenus::bind);
            }
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("mffs")) {
                CompatibilityRegistrations.register("mffs", () ->
                        com.salts_inventory_update.compat.fieldnet.FieldMenus.bind(ITEM_SLOTS));
            }
        }));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            com.salts_inventory_update.compat.nativewindows.PylonSlots.bind(ITEM_SLOTS);
            com.salts_inventory_update.compat.nativewindows.InventoryManagerMenus.install(ITEM_SLOTS);
        }));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() ->
            com.salts_inventory_update.compat.nativewindows.VestMenus.bind(ITEM_SLOTS)));
        // Resolve the optional scanner only after deferred item registration has completed.
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() ->
            CompatibilityRegistrations.initialize("thaumaturge", "com.salts_inventory_update.compat.thaumaturge.Thaumometer",
                "initialize", com.salts_inventory_update.api.integration.DesktopEnvironment::isModLoaded)));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            CompatibilityBootstrap.initializeClient();
            net.neoforged.fml.ModList.get().getModContainerById("artifacts")
                    .filter(mod -> mod.getModInfo().getVersion().toString().equals("13.2.5"))
                    .ifPresent(mod -> NeoForge.EVENT_BUS.addListener((ItemTooltipEvent tooltip) -> {
                        if (tooltip.getEntity() != null && tooltip.getEntity().level().isClientSide())
                            ArtifactToggle.append(tooltip.getItemStack(), tooltip.getToolTip());
                    }));
        }));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(
                com.salts_inventory_update.compat.betterblockz.BetterBlockVariants::installClient));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() ->
                com.salts_inventory_update.compat.nativewindows.IronFurnaceWindow.install(false)));
        com.salts_inventory_update.compat.sophisticated.SophisticatedCompatBootstrap.initialize(bus);
        com.salts_inventory_update.compat.curios.CuriosCompatBootstrap.initialize(bus);
    }
}
