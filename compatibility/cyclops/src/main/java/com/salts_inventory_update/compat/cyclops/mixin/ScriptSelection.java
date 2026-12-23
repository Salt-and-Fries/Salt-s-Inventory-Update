package com.salts_inventory_update.compat.cyclops.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.inventory.container.ContainerTerminalScripting", remap = false)
public interface ScriptSelection {
    @Accessor("activeDiskId") int siu$activeDiskId();
    @Accessor("activeScriptPathId") int siu$activeScriptPathId();
    @Accessor("selectionId") int siu$selectionId();
}
