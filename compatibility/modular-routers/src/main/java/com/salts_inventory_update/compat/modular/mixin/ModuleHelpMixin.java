package com.salts_inventory_update.compat.modular.mixin;

import com.salts_inventory_update.compat.modular.RouterHelp;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "me.desht.modularrouters.container.ModuleMenu", remap = false)
abstract class ModuleHelpMixin implements RouterHelp {
    @Unique private final Popup siu$help = new Popup();
    @Override public Popup siu$popup() { return siu$help; }
}
