package com.salts_inventory_update.compat.ae2.extended.mixin;

import com.salts_inventory_update.compat.ae2.menu.ToolboxProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Applied Flux supplies getToolbox() on all its Pattern Provider extensions. */
@Pseudo
@Mixin(targets = "com.glodblock.github.appflux.util.helpers.IUpgradableMenu", remap = false)
public interface AppliedFluxToolboxMixin extends ToolboxProvider { }
