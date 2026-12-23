package com.salts_inventory_update.compat.modular.mixin;

import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.desht.modularrouters.network.RouterSettingsMessage", remap = false)
public interface RouterSettingsReader {
    @Accessor("pos") BlockPos siu$position();
}
