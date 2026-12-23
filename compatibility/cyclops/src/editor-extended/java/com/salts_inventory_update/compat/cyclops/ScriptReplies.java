package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsMenus.route;
import static com.salts_inventory_update.compat.cyclops.CyclopsUpdates.allow;
import static com.salts_inventory_update.compat.cyclops.ScriptControls.present;

import com.salts_inventory_update.compat.cyclops.mixin.ScriptRename;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.integratedscripting.inventory.container.ContainerTerminalScripting;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingDeleteScriptPacket;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingModifiedScriptPacket;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingRenameScriptPacket;
import org.cyclops.integratedscripting.network.packet.TerminalScriptingSyntaxErrorPacket;

final class ScriptReplies {
    private ScriptReplies() {}

    static void register(MenuType<AbstractContainerMenu> type) {
        allow(type, TerminalScriptingModifiedScriptPacket.ID, TerminalScriptingModifiedScriptPacket.CODEC);
        allow(type, TerminalScriptingDeleteScriptPacket.ID, TerminalScriptingDeleteScriptPacket.CODEC);
        route(type, TerminalScriptingRenameScriptPacket.ID, TerminalScriptingRenameScriptPacket.CODEC,
                (menu, packet) -> rename(menu, (ScriptRename) packet));
        allow(type, TerminalScriptingSyntaxErrorPacket.ID, TerminalScriptingSyntaxErrorPacket.CODEC);
    }

    private static boolean rename(AbstractContainerMenu menu, ScriptRename rename) {
        if (!(menu instanceof ContainerTerminalScripting terminal)
                || !present(terminal, rename.siu$disk(), rename.siu$from())) return false;
        var name = rename.siu$to();
        if (name == null || name.isBlank() || name.contains("\\") || name.contains("/")) return false;
        try {
            var target = Path.of(name);
            return !target.isAbsolute() && target.normalize().equals(target)
                    && !name.equals("..") && !present(terminal, rename.siu$disk(), name);
        } catch (InvalidPathException invalid) {
            return false;
        }
    }
}
