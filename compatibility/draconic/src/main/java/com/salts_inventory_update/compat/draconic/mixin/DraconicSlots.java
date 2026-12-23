package com.salts_inventory_update.compat.draconic.mixin;

import codechicken.lib.gui.modular.elements.GuiElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "codechicken.lib.gui.modular.elements.GuiSlots", remap = false)
public interface DraconicSlots {
    @Invoker("updateSlots")
    void siu$positionCells(GuiElement<?> root);
}
