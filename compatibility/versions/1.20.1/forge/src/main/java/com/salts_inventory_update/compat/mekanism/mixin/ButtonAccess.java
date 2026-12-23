package com.salts_inventory_update.compat.mekanism.mixin;

import mekanism.common.network.to_server.PacketGuiButtonPress;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.common.network.to_server.PacketGuiButtonPress", remap = false)
public interface ButtonAccess {
    @Accessor("entityID") int siu$entity();
    @Accessor("entityButton") PacketGuiButtonPress.ClickedEntityButton siu$robit();
    @Accessor("tileButton") PacketGuiButtonPress.ClickedTileButton siu$tile();
    @Accessor("tilePosition") BlockPos siu$position();
    @Accessor("extra") int siu$value();
    @Accessor("hand") InteractionHand siu$hand();
    @Accessor("itemButton") PacketGuiButtonPress.ClickedItemButton siu$item();
}
