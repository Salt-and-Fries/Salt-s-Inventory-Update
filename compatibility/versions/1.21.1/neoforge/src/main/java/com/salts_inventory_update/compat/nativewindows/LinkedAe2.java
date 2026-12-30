package com.salts_inventory_update.compat.nativewindows;

import appeng.blockentity.crafting.CraftingBlockEntity;
import appeng.blockentity.crafting.MolecularAssemblerBlockEntity;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.blockentity.misc.CellWorkbenchBlockEntity;
import appeng.blockentity.misc.CondenserBlockEntity;
import appeng.blockentity.misc.InscriberBlockEntity;
import appeng.blockentity.misc.InterfaceBlockEntity;
import appeng.blockentity.misc.VibrationChamberBlockEntity;
import appeng.blockentity.networking.ControllerBlockEntity;
import appeng.blockentity.networking.WirelessAccessPointBlockEntity;
import appeng.blockentity.spatial.SpatialAnchorBlockEntity;
import appeng.blockentity.spatial.SpatialIOPortBlockEntity;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.blockentity.storage.IOPortBlockEntity;
import appeng.blockentity.storage.MEChestBlockEntity;
import appeng.blockentity.storage.SkyChestBlockEntity;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.InteractionUtil;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Only these AE2 root menus use a block locator. Parts, held items and submenus need other context. */
public final class LinkedAe2 {
    private LinkedAe2() {}

    public static void initialize() {
        DesktopServerApi.registerLinkedMenus("ae2", LinkedAe2::open);
    }

    private static boolean open(ServerPlayer player, BlockPos pos, ResourceLocation id) {
        var tile = player.serverLevel().getBlockEntity(pos);
        if (tile == null || tile.isRemoved()) return false;
        if (id.getPath().equals("basic_cell_chest") && tile instanceof MEChestBlockEntity chest) {
            // Only the top opens the cell browser. Recheck that the installed cell is readable.
            chest.openGui(player);
            return true;
        }
        boolean matches = switch (id.getPath()) {
            case "drive" -> tile instanceof DriveBlockEntity;
            case "me_chest" -> tile instanceof MEChestBlockEntity;
            case "skychest" -> tile instanceof SkyChestBlockEntity;
            case "ioport" -> tile instanceof IOPortBlockEntity;
            case "cellworkbench" -> tile instanceof CellWorkbenchBlockEntity;
            case "condenser" -> tile instanceof CondenserBlockEntity;
            case "inscriber" -> tile instanceof InscriberBlockEntity;
            case "interface" -> tile instanceof InterfaceBlockEntity;
            case "vibrationchamber" -> tile instanceof VibrationChamberBlockEntity;
            case "craftingcpu" -> tile instanceof CraftingBlockEntity;
            case "molecular_assembler" -> tile instanceof MolecularAssemblerBlockEntity;
            case "pattern_provider" -> tile instanceof PatternProviderBlockEntity;
            case "spatialanchor" -> tile instanceof SpatialAnchorBlockEntity;
            case "spatialioport" -> tile instanceof SpatialIOPortBlockEntity;
            case "controller_networkstatus" -> tile instanceof ControllerBlockEntity;
            case "wireless_access_point" -> tile instanceof WirelessAccessPointBlockEntity;
            default -> false;
        };
        if (!matches) return false;
        if (tile instanceof CondenserBlockEntity && InteractionUtil.isInAlternateUseMode(player)) return true;
        // Alternate use on a crafting unit removes an upgrade. A linked request is menu-only.
        if (tile instanceof CraftingBlockEntity cpu
                && (InteractionUtil.isInAlternateUseMode(player) || !cpu.isFormed() || !cpu.isActive())) return true;
        MenuOpener.open(BuiltInRegistries.MENU.get(id), player, MenuLocators.forBlockEntity(tile));
        return true;
    }
}
