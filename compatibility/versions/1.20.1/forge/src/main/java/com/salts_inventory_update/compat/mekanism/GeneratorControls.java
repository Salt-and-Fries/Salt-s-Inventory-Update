package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.compat.mekanism.mixin.GeneratorAccess;
import com.salts_inventory_update.compat.mekanism.mixin.GeneratorButtonAccess;
import mekanism.common.tile.prefab.TileEntityMultiblock;
import mekanism.generators.common.network.to_server.PacketGeneratorsGuiInteract;
import mekanism.generators.common.network.to_server.PacketGeneratorsGuiInteract.GeneratorsGuiInteraction;
import mekanism.generators.common.network.to_server.PacketGeneratorsGuiButtonPress;
import mekanism.generators.common.network.to_server.PacketGeneratorsGuiButtonPress.ClickedGeneratorsTileButton;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Loaded only after finding an actual Generators menu. Keep the optional codecs out of the base mod bindings. */
final class GeneratorControls {
    private GeneratorControls() {}

    static void bind(MenuType<AbstractContainerMenu> type, String path) {
        if (path.equals("industrial_turbine") || path.equals("turbine_stats")
                || path.equals("fission_reactor") || path.equals("fission_reactor_stats")
                || path.startsWith("fusion_reactor_") && !path.endsWith("_logic_adapter")) {
            MachinePackets.bind(type, PacketGeneratorsGuiButtonPress.class, PacketGeneratorsGuiButtonPress::decode,
                    (context, packet) -> {
                if (!MekanismMachines.accessible(context.player(), context.menu())
                        || !(MekanismMachines.owner(context.menu()) instanceof TileEntityMultiblock<?> tile)
                        || !tile.getMultiblock().isFormed()) return;
                var click = (GeneratorButtonAccess) packet;
                if (click.siu$value() != 0 || !tile.getBlockPos().equals(click.siu$position()) || !canOpen(path, click.siu$button())) {
                    context.reject("Unavailable generator tab");
                    return;
                }
                MachinePackets.handle(context, packet);
            });
        }

        var expected = switch (path) {
            case "fusion_reactor_fuel", "fission_reactor_stats" -> GeneratorsGuiInteraction.INJECTION_RATE;
            case "fission_reactor" -> GeneratorsGuiInteraction.FISSION_ACTIVE;
            case "fission_reactor_logic_adapter", "fusion_reactor_logic_adapter" -> GeneratorsGuiInteraction.LOGIC_TYPE;
            default -> null;
        };
        if (expected == null) return;
        MachinePackets.bind(type, PacketGeneratorsGuiInteract.class, PacketGeneratorsGuiInteract::decode, (context, packet) -> {
            if (!MekanismMachines.accessible(context.player(), context.menu())) return;
            var tile = MekanismMachines.owner(context.menu());
            var action = (GeneratorAccess) packet;
            if (!tile.getBlockPos().equals(action.siu$position()) || action.siu$action() != expected
                    || !Double.isFinite(action.siu$value())) {
                context.reject("Invalid generator control");
                return;
            }
            expected.consume(tile, context.player(), action.siu$value());
            context.broadcastChanges();
        });
    }

    private static boolean canOpen(String path, ClickedGeneratorsTileButton button) {
        return switch (path) {
            case "industrial_turbine", "fission_reactor" -> button == ClickedGeneratorsTileButton.TAB_STATS;
            case "turbine_stats", "fission_reactor_stats" -> button == ClickedGeneratorsTileButton.TAB_MAIN;
            case "fusion_reactor_controller", "fusion_reactor_fuel", "fusion_reactor_heat", "fusion_reactor_stats" ->
                switch (button) {
                    case TAB_HEAT -> !path.equals("fusion_reactor_heat");
                    case TAB_FUEL -> !path.equals("fusion_reactor_fuel");
                    case TAB_STATS -> !path.equals("fusion_reactor_stats");
                    case TAB_MAIN -> false; // Fusion returns through Mekanism's ordinary back button.
                };
            default -> false;
        };
    }
}
