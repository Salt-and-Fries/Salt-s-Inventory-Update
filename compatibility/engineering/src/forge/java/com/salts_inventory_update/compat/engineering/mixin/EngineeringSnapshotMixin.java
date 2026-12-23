package com.salts_inventory_update.compat.engineering.mixin;

import blusunrize.immersiveengineering.common.gui.sync.GenericDataSerializers.DataPair;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.common.network.MessageContainerData", remap = false)
public interface EngineeringSnapshotMixin {
    @Accessor("synced") List<Pair<Integer, DataPair<?>>> siu$fields();
}
