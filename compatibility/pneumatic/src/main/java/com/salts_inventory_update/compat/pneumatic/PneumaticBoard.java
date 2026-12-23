package com.salts_inventory_update.compat.pneumatic;

import me.desht.pneumaticcraft.common.hacking.secstation.ISimulationController;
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
