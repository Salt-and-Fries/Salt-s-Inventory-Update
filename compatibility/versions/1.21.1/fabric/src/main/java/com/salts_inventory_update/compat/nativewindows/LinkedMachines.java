package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityBootstrap;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

/** Rebuild a publisher's provider from the current block. Never replay the player's item use. */
public final class LinkedMachines {
    private LinkedMachines() {}

    public static void initialize() {
        if (DesktopEnvironment.isModLoaded("powah"))
            CompatibilityRegistrations.register("powah", LinkedMachines::bindPowah);
        if (!DesktopEnvironment.isModLoaded("neoforge")) return;
        CompatibilityBootstrap.initialize("ae2", "com.salts_inventory_update.compat.nativewindows.LinkedAe2", "initialize");
        CompatibilityBootstrap.initialize("mekanism", "com.salts_inventory_update.compat.nativewindows.LinkedMekanism", "initialize");
        CompatibilityBootstrap.initialize("create", "com.salts_inventory_update.compat.nativewindows.LinkedCreate", "initialize");
    }

    private static void bindPowah() {
        try {
            var method = Class.forName("owmii.powah.lib.block.AbstractBlock").getMethod("getContainer",
                    int.class, Inventory.class, Class.forName("owmii.powah.lib.block.AbstractTileEntity"), BlockHitResult.class);
            DesktopServerApi.registerLinkedMenus("powah", (player, pos, id) -> openPowah(player, pos, id, method));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Powah machine menu factory", failure);
        }
    }

    private static boolean openPowah(ServerPlayer player, BlockPos pos, ResourceLocation id, Method factory) {
        // Only these factories ignore the hit. Cables require the original connector face.
        String owner = switch (id.getPath()) {
            case "energy_cell" -> "energycell.EnergyCellBlock";
            case "ender_cell" -> "ender.EnderCellBlock";
            case "discharger" -> "discharger.EnergyDischargerBlock";
            case "energy_hopper" -> "hopper.EnergyHopperBlock";
            case "furnator" -> "furnator.FurnatorBlock";
            case "magmator" -> "magmator.MagmatorBlock";
            case "player_transmitter" -> "transmitter.PlayerTransmitterBlock";
            case "reactor" -> "reactor.ReactorBlock";
            case "solar" -> "solar.SolarBlock";
            case "thermo" -> "thermo.ThermoBlock";
            default -> null;
        };
        if (owner == null) return false;
        var tile = player.serverLevel().getBlockEntity(pos);
        if (tile == null || tile.isRemoved() || !factory.getParameterTypes()[2].isInstance(tile)) return true;
        var block = tile.getBlockState().getBlock();
        if (!block.getClass().getName().equals("owmii.powah.block." + owner)) return true;
        // As in AbstractBlock, let getContainer validate the live tile (including reactor
        // controllers). PowahWindows writes its actual position from the resulting menu.
        var provider = new SimpleMenuProvider((menuId, inventory, user) -> {
            try {
                return (AbstractContainerMenu) factory.invoke(block, menuId, inventory, tile, null);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Could not create " + id, failure);
            }
        }, new ItemStack(block).getHoverName());
        DesktopSessions.openMenuSession(player, provider, null);
        return true;
    }
}
