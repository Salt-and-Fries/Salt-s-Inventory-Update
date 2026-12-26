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
        "com.github.glodblock.extendedae.container.ContainerExInterface",
        "com.glodblock.github.extendedae.container.ContainerExInterface",
        "com.glodblock.github.extendedae.xmod.appliede.containers.ContainerExEMCInterface"
}, remap = false)
abstract class InterfacePageMixin {
    // showPage joins a config row and its storage row on every redraw. AE2's
    // getSlots returns a live multimap view. Only the temporary union may grow.
    @ModifyVariable(method = "showPage(I)V", at = @At("STORE"), ordinal = 0, require = 1, allow = 1)
    private List<Slot> siu$copyConfigRow(List<Slot> row) {
        return new ArrayList<>(row);
    }
}
