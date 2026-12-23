package com.salts_inventory_update.compat.nativewindows.mixin;

import com.yogpc.qp.machine.MachineStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.yogpc.qp.machine.storage.DebugStorageEntity", remap = false)
public interface QuarryDebugStorage {
    @Accessor("storage") MachineStorage siu$storage();
}
