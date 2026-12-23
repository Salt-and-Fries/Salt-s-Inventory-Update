package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsMenus.route;

import com.salts_inventory_update.compat.cyclops.mixin.ScriptFile;
import com.salts_inventory_update.compat.cyclops.mixin.ScriptSelection;
import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.helper.ValueNotifierHelpers;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integratedscripting.inventory.container.ContainerTerminalScripting;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingCreateNewScriptPacket;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingDeleteScriptPacket;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingModifiedScriptPacket;

final class ScriptControls {
    private ScriptControls() {}

    static void register(MenuType<AbstractContainerMenu> type) {
        route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, ScriptControls::value);
        // Creation assigns the name on the server and checks the connected disk.
        route(type, TerminalScriptingCreateNewScriptPacket.ID, TerminalScriptingCreateNewScriptPacket.CODEC);
        route(type, TerminalScriptingModifiedScriptPacket.ID, TerminalScriptingModifiedScriptPacket.CODEC,
                (menu, packet) -> existing(menu, (ScriptFile) packet));
        route(type, TerminalScriptingDeleteScriptPacket.ID, TerminalScriptingDeleteScriptPacket.CODEC,
                (menu, packet) -> existing(menu, (ScriptFile) packet));
        ScriptReplies.register(type);
    }

    private static boolean value(AbstractContainerMenu menu, ValueNotifyPacket packet) {
        if (!(menu instanceof ContainerTerminalScripting terminal)) return false;
        var ids = (ScriptSelection) terminal;
        var fields = (ValueFields) packet;
        int id = fields.siu$valueId();
        var data = fields.siu$value();
        if (data.size() != 1) return false;
        var tag = data.get(ValueNotifierHelpers.KEY);
        if (id == ids.siu$activeDiskId() && tag instanceof IntTag number) {
            int disk = CyclopsInt.get(number);
            return disk == -1 || terminal.getAvailableDisks().contains(disk);
        }
        if (!(tag instanceof StringTag)) return false;
        if (id == ids.siu$selectionId()) return true;
        if (id != ids.siu$activeScriptPathId()) return false;
        if (StringTag.valueOf("").equals(tag)) return true;
        var files = terminal.getLastScripts().get(terminal.getActiveDisk());
        return files != null && files.keySet().stream().anyMatch(path -> StringTag.valueOf(path.toString()).equals(tag));
    }

    private static boolean existing(AbstractContainerMenu menu, ScriptFile file) {
        return menu instanceof ContainerTerminalScripting terminal
                && present(terminal, file.siu$disk(), file.siu$path());
    }

    static boolean present(ContainerTerminalScripting terminal, int disk, String name) {
        var files = terminal.getLastScripts().get(disk);
        return terminal.getAvailableDisks().contains(disk) && files != null
                && files.keySet().stream().anyMatch(path -> path.toString().equals(name));
    }
}
