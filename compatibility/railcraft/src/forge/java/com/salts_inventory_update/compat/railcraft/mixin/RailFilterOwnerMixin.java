package com.salts_inventory_update.compat.railcraft.mixin;

import com.salts_inventory_update.compat.railcraft.RailFilterTarget;
import java.util.List;
import mods.railcraft.client.gui.screen.inventory.RailcraftMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The anonymous target stores its slot but no reference to the owning screen. */
@Pseudo
@Mixin(targets = "mods.railcraft.integrations.jei.GhostIngredientHandler", remap = false)
abstract class RailFilterOwnerMixin {
    @Inject(method = "getTargetsTyped(Lmods/railcraft/client/gui/screen/inventory/RailcraftMenuScreen;Lmezz/jei/api/ingredients/ITypedIngredient;Z)Ljava/util/List;",
            at = @At("RETURN"))
    private void siu$bind(RailcraftMenuScreen<?> screen, @Coerce Object ingredient, boolean start,
                          CallbackInfoReturnable<List<?>> result) {
        for (var target : result.getReturnValue())
            if (target instanceof RailFilterTarget filter) filter.siu$source(screen);
    }
}
