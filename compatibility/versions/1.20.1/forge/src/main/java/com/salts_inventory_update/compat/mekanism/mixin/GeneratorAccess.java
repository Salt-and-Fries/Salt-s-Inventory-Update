package com.salts_inventory_update.compat.mekanism.mixin;

import mekanism.generators.common.network.to_server.PacketGeneratorsGuiInteract.GeneratorsGuiInteraction;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.generators.common.network.to_server.PacketGeneratorsGuiInteract", remap = false)
public interface GeneratorAccess {
    @Accessor("interaction") GeneratorsGuiInteraction siu$action();
    @Accessor("tilePosition") BlockPos siu$position();
    @Accessor("extra") double siu$value();
}
