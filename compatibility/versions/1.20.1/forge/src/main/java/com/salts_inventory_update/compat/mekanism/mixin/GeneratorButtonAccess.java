package com.salts_inventory_update.compat.mekanism.mixin;

import mekanism.generators.common.network.to_server.PacketGeneratorsGuiButtonPress.ClickedGeneratorsTileButton;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.generators.common.network.to_server.PacketGeneratorsGuiButtonPress", remap = false)
public interface GeneratorButtonAccess {
    @Accessor("tileButton") ClickedGeneratorsTileButton siu$button();
    @Accessor("tilePosition") BlockPos siu$position();
    @Accessor("extra") int siu$value();
}
