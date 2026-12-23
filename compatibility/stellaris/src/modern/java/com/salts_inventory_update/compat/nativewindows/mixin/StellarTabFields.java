package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.core.BlockPos;
import org.exodusstudio.stellaris.common.network.packets.OpenBlockEntityMenusPacket.BlockEntityMenuProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = {
        "org.exodusstudio.stellaris.common.network.packets.OpenBlockEntityMenusPacket"
}, remap = false)
public interface StellarTabFields {
    @Accessor("stationPos") BlockPos siu$position();
    @Accessor("menuProvider") BlockEntityMenuProvider siu$destination();
}
