package com.salts_inventory_update.compat.cyclops.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.network.packet.TerminalScriptingRenameScriptPacket", remap = false)
public interface ScriptRename {
    @Accessor("disk") int siu$disk();
    @Accessor("from") String siu$from();
    @Accessor("to") String siu$to();
}
