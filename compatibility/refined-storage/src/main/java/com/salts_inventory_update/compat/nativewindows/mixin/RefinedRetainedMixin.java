package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.support.containermenu.ExtendedMenuProvider;
import com.refinedmods.refinedstorage.common.support.containermenu.NetworkNodeMenuProvider;
import com.salts_inventory_update.api.server.desktop.DesktopRetainedBlockMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Only menus whose server stillValid checks the owning block entity. RS opens
 * these directly in AbstractBaseBlock, bypassing BlockState.getMenuProvider. */
@Pseudo
@Mixin(targets = {
        "com.refinedmods.refinedstorage.common.autocrafting.autocrafter.AutocrafterContainerMenu",
        "com.refinedmods.refinedstorage.common.autocrafting.autocraftermanager.AutocrafterManagerContainerMenu",
        "com.refinedmods.refinedstorage.common.autocrafting.monitor.AutocraftingMonitorContainerMenu",
        "com.refinedmods.refinedstorage.common.constructordestructor.ConstructorContainerMenu",
        "com.refinedmods.refinedstorage.common.constructordestructor.DestructorContainerMenu",
        "com.refinedmods.refinedstorage.common.controller.ControllerContainerMenu",
        "com.refinedmods.refinedstorage.common.detector.DetectorContainerMenu",
        "com.refinedmods.refinedstorage.common.exporter.ExporterContainerMenu",
        "com.refinedmods.refinedstorage.common.iface.InterfaceContainerMenu",
        "com.refinedmods.refinedstorage.common.importer.ImporterContainerMenu",
        "com.refinedmods.refinedstorage.common.networking.NetworkTransmitterContainerMenu",
        "com.refinedmods.refinedstorage.common.networking.RelayContainerMenu",
        "com.refinedmods.refinedstorage.common.networking.WirelessTransmitterContainerMenu",
        "com.refinedmods.refinedstorage.common.security.SecurityManagerContainerMenu",
        "com.refinedmods.refinedstorage.common.storage.diskdrive.DiskDriveContainerMenu",
        "com.refinedmods.refinedstorage.common.storage.diskinterface.DiskInterfaceContainerMenu",
        "com.refinedmods.refinedstorage.common.storage.externalstorage.ExternalStorageContainerMenu",
        "com.refinedmods.refinedstorage.common.storage.storageblock.StorageBlockContainerMenu",
        "com.refinedmods.refinedstorage.common.storagemonitor.AutocraftingStorageMonitorContainerMenu",
        "com.refinedmods.refinedstorage.common.storagemonitor.StorageMonitorContainerMenu",
        "com.ultramega.cabletiers.common.autocrafting.autocrafter.TieredAutocrafterContainerMenu",
        "com.ultramega.cabletiers.common.constructordestructor.TieredConstructorContainerMenu",
        "com.ultramega.cabletiers.common.constructordestructor.TieredDestructorContainerMenu",
        "com.ultramega.cabletiers.common.exporter.TieredExporterContainerMenu",
        "com.ultramega.cabletiers.common.iface.TieredInterfaceContainerMenu",
        "com.ultramega.cabletiers.common.importer.TieredImporterContainerMenu",
        "com.ultramega.cabletiers.common.storage.diskinterface.TieredDiskInterfaceContainerMenu",
        "edivad.extrastorage.advancedexporter.AdvancedExporterContainerMenu",
        "edivad.extrastorage.advancedimporter.AdvancedImporterContainerMenu",
        "edivad.extrastorage.autocrafting.advancedautocrafter.AdvancedAutocrafterContainerMenu",
        "edivad.extrastorage.storage.advancedstorageblock.AdvancedStorageBlockContainerMenu",
        "com.ultramega.stepcrafter.common.stepcrafter.StepCrafterContainerMenu",
        "com.ultramega.stepcrafter.common.stepcrafter.manager.StepCrafterManagerContainerMenu",
        "com.ultramega.stepcrafter.common.stepcrafter.stepcraftingmonitor.StepCraftingMonitorContainerMenu",
        "com.ultramega.stepcrafter.common.steprequester.StepRequesterContainerMenu",
        "com.ultramega.stepcrafter.common.steprequester.manager.StepRequesterManagerContainerMenu",
        "com.ultramega.refinedflowanalytics.container.FlowDetectorContainerMenu",
        "com.ultramega.refinedflowanalytics.container.FlowGridContainerMenu",
        "com.ultramega.refinedflowanalytics.container.FlowMonitorContainerMenu",
        "com.ultramega.refinedtypes.networkenergizer.NetworkEnergizerContainerMenu"
}, remap = false)
abstract class RefinedRetainedMixin implements DesktopRetainedBlockMenu {
    @Override public boolean canResumeDesktopMenu(ServerPlayer player, BlockEntity source) {
        if (source instanceof NetworkNodeMenuProvider node) return node.canOpen(player);
        // Autocrafters, Step Crafter/Requester and Flow Grid use the plain
        // opening provider. Their original opening path has no network OPEN gate.
        return source instanceof ExtendedMenuProvider<?>;
    }
}
