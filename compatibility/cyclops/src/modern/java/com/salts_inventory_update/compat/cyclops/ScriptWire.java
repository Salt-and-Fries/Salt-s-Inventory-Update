package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsWire.route;

import com.salts_inventory_update.compat.cyclops.mixin.ScriptFile;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingCreateNewScriptPacket;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingDeleteScriptPacket;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingModifiedScriptPacket;

final class ScriptWire {
    private ScriptWire() {}

    static void register(MenuType<AbstractContainerMenu> type) {
        route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, ScriptControls::value);
        // Creation assigns the name on the server and checks the connected disk.
        route(type, TerminalScriptingCreateNewScriptPacket.ID, TerminalScriptingCreateNewScriptPacket.CODEC);
        route(type, TerminalScriptingModifiedScriptPacket.ID, TerminalScriptingModifiedScriptPacket.CODEC,
                (menu, packet) -> ScriptControls.existing(menu, (ScriptFile) packet));
        route(type, TerminalScriptingDeleteScriptPacket.ID, TerminalScriptingDeleteScriptPacket.CODEC,
                (menu, packet) -> ScriptControls.existing(menu, (ScriptFile) packet));
        ScriptReplies.register(type);
    }
}
