package com.salts_inventory_update.compat.modular.mixin;

import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read-only input state required to evaluate the original Modular Routers predicates. */
@Mixin(value = EditBox.class, remap = false)
public interface EditBoxSelection {
    @Accessor("highlightPos") int siu$highlightPos();
    @Accessor("maxLength") int siu$maxLength();
}
