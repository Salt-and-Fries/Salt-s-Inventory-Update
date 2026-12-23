package com.salts_inventory_update.compat.cyclops.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = {"org.cyclops.integratedscripting.network.packet.TerminalScriptingModifiedScriptPacket",
        "org.cyclops.integratedscripting.network.packet.TerminalScriptingDeleteScriptPacket"}, remap = false)
public interface ScriptFile {
    @Accessor("disk") int siu$disk();
    @Accessor("path") String siu$path();
}
