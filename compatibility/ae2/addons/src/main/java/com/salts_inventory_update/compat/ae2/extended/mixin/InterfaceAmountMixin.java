package com.salts_inventory_update.compat.ae2.extended.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = {
        "com.github.glodblock.extendedae.client.gui.GuiExInterface",
        "com.glodblock.github.extendedae.client.gui.GuiExInterface",
        "com.glodblock.github.extendedae.xmod.appliede.guis.GuiExEMCInterface"
}, remap = false)
abstract class InterfaceAmountMixin {
    // The amount controls need all four config rows. Joining the live rows
    // instead changes the first row every time a screen is built for this menu.
    @ModifyVariable(method = "<init>", at = @At("STORE"), ordinal = 0, require = 1, allow = 1)
    private List<Slot> siu$collectAmountSlots(List<Slot> firstRow) {
        return new ArrayList<>(firstRow);
    }
}
