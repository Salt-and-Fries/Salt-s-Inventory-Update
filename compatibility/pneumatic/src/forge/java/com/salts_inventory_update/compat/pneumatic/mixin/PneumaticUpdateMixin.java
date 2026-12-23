package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.compat.pneumatic.PneumaticWire;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.common.network.PacketUpdateGui", remap = false)
abstract class PneumaticUpdateMixin implements PneumaticWire.Update {
    @Shadow @Final private int syncId;
    @Shadow @Final private Object value;

    @Override public int siu$fieldIndex() { return syncId; }
    @Override public Object siu$fieldValue() { return value; }
}
