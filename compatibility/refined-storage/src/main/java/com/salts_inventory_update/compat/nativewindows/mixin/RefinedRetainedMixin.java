package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.autocrafting.autocrafter.AutocrafterBlockEntity;
import com.refinedmods.refinedstorage.common.autocrafting.autocrafter.AutocrafterContainerMenu;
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
        "com.refinedmods.refinedstorage.common.storagemonitor.StorageMonitorContainerMenu"
}, remap = false)
abstract class RefinedRetainedMixin implements DesktopRetainedBlockMenu {
    @Override public boolean canResumeDesktopMenu(ServerPlayer player, BlockEntity source) {
        if (source instanceof NetworkNodeMenuProvider node) return node.canOpen(player);
        // Autocrafters use a plain ExtendedMenuProvider and no network OPEN gate.
        return (Object) this instanceof AutocrafterContainerMenu && source instanceof AutocrafterBlockEntity;
    }
}
