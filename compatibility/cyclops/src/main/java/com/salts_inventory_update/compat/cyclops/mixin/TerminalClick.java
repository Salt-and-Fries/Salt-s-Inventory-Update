package com.salts_inventory_update.compat.cyclops.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientSlotClickPacket", remap = false)
public interface TerminalClick {
    @Accessor("tabId") String siu$tabId();
    @Accessor("clickType") int siu$clickType();
    @Accessor("hoveredContainerSlot") int siu$hoveredContainerSlot();
    @Accessor("ingredientName") String siu$ingredientName();
}
