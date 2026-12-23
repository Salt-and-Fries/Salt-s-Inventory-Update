package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import mekanism.common.tile.prefab.TileEntityMultiblock;
import mekanism.generators.common.network.to_server.PacketGeneratorsGuiInteract;
import mekanism.generators.common.network.to_server.PacketGeneratorsGuiInteract.GeneratorsGuiInteraction;
import mekanism.generators.common.network.to_server.PacketGeneratorsTileButtonPress;
import mekanism.generators.common.network.to_server.PacketGeneratorsTileButtonPress.ClickedGeneratorsTileButton;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Loaded only after finding an actual Generators menu. Keep the optional codecs out of the base mod bindings. */
final class GeneratorControls {
    private GeneratorControls() {}

    static void bind(MenuType<AbstractContainerMenu> type, String path) {
        if (path.equals("industrial_turbine") || path.equals("turbine_stats")
                || path.equals("fission_reactor") || path.equals("fission_reactor_stats")
                || path.startsWith("fusion_reactor_") && !path.endsWith("_logic_adapter")) {
            DesktopServerApi.registerNativePayload(type, PacketGeneratorsTileButtonPress.TYPE.id(), context -> {
                var player = context.player();
                if (!context.visible() || !MekanismMachines.accessible(player, context.menu())) return;
                if (!(MekanismMachines.owner(context.menu()) instanceof TileEntityMultiblock<?> tile)
                        || !tile.getMultiblock().isFormed()) return;
                var packet = DesktopPayloadCodecs.decode(player.registryAccess(),
                        PacketGeneratorsTileButtonPress.STREAM_CODEC, context.data());
                var button = packet.buttonClicked();
                if (!tile.getBlockPos().equals(packet.pos()) || !canOpen(path, button)) {
                    context.reject("Unavailable generator tab");
                    return;
                }
                var provider = button.getProvider(tile);
                if (provider == null) return;
                DesktopSessions.withSessionTransition(player, context.sessionId(), () -> player.openMenu(provider, buf -> {
                    buf.writeBlockPos(tile.getBlockPos());
                    if (button == ClickedGeneratorsTileButton.TAB_MAIN) tile.encodeExtraContainerData(buf);
                }));
            });
        }

        var expected = switch (path) {
            case "fusion_reactor_fuel", "fission_reactor_stats" -> GeneratorsGuiInteraction.INJECTION_RATE;
            case "fission_reactor" -> GeneratorsGuiInteraction.FISSION_ACTIVE;
            case "fission_reactor_logic_adapter", "fusion_reactor_logic_adapter" -> GeneratorsGuiInteraction.LOGIC_TYPE;
            default -> null;
        };
        if (expected == null) return;
        DesktopServerApi.registerNativePayload(type, PacketGeneratorsGuiInteract.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !MekanismMachines.accessible(player, context.menu())) return;
            var tile = MekanismMachines.owner(context.menu());
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(),
                    PacketGeneratorsGuiInteract.STREAM_CODEC, context.data());
            if (!tile.getBlockPos().equals(packet.tilePosition()) || packet.interaction() != expected
                    || !Double.isFinite(packet.extra())) {
                context.reject("Invalid generator control");
                return;
            }
            expected.consume(tile, player, packet.extra());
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
