package com.salts_inventory_update.compat.pneumatic;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import me.desht.pneumaticcraft.common.hacking.secstation.ISimulationController;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import me.desht.pneumaticcraft.common.inventory.SecurityStationHackingMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Both the station and its puzzle treat leaving the vanilla menu as forfeiting.
 * Mirror only their ownership reads, without installing a global player menu. */
public interface PneumaticBoard {
    SecurityStationHackingMenu siu$board();
    void siu$board(SecurityStationHackingMenu menu);

    static void opened(AbstractContainerMenu owner, Player player) {
        if (!(owner instanceof SecurityStationHackingMenu menu)) return;
        var controller = PneumaticWire.simulation(menu);
        if (controller instanceof PneumaticBoard board && controller.getHacker() == player)
            board.siu$board(menu);
    }

    // Like the publisher, reopen after cleanup. Only a live, owned practice
    // board can return. An individual close request never confers permission.
    static void returnFromPractice(AbstractContainerMenu owner, ServerPlayer player) {
        if (!(owner instanceof SecurityStationHackingMenu menu)) return;
        var controller = PneumaticWire.simulation(menu);
        var station = PneumaticWire.station(menu);
        if (!(controller instanceof PneumaticBoard board) || board.siu$board() != menu
                || !controller.isJustTesting() || controller.getHacker() != player
                || !(station instanceof MenuProvider provider) || !menu.stillValid(player)) return;
        var level = player.serverLevel();
        var server = level.getServer();
        var pos = station.getBlockPos();
        server.tell(new TickTask(server.getTickCount(), () -> {
            if (server.getPlayerList().getPlayer(player.getUUID()) != player || !player.isAlive()
                    || player.isSpectator() || player.serverLevel() != level || player.containerMenu != player.inventoryMenu
                    || station.isRemoved() || !level.hasChunkAt(pos) || level.getBlockEntity(pos) != station
                    || !menu.stillValid(player) || !DesktopSessions.shouldCapture(player)) return;
            var current = PneumaticWire.simulation(menu);
            if (current != null && current != controller) return;
            DesktopSessions.openMenuSession(player, provider, buffer -> buffer.writeBlockPos(pos));
        }));
    }

    static void closed(AbstractContainerMenu owner) {
        if (!(owner instanceof SecurityStationHackingMenu menu)) return;
        if (PneumaticWire.simulation(menu) instanceof PneumaticBoard board && board.siu$board() == menu)
            board.siu$board(null);
    }

    static AbstractContainerMenu active(ISimulationController controller, AbstractContainerMenu current) {
        if (controller instanceof PneumaticBoard board) {
            var menu = board.siu$board();
            if (menu != null && PneumaticWire.simulation(menu) == controller) return menu;
        }
        return current;
    }
}
