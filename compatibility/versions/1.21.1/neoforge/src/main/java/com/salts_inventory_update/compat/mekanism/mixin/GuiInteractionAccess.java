package com.salts_inventory_update.compat.mekanism.mixin;

import mekanism.common.network.to_server.PacketGuiInteract;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read the upstream decoded action. Only a session's own tile or entity may receive it. */
@Pseudo
@Mixin(targets = "mekanism.common.network.to_server.PacketGuiInteract", remap = false)
public interface GuiInteractionAccess {
    @Accessor("entityID") int siu$entity();
    @Accessor("entityInteraction") PacketGuiInteract.GuiInteractionEntity siu$entityAction();
    @Accessor("tilePosition") BlockPos siu$position();
    @Accessor("interaction") PacketGuiInteract.GuiInteraction siu$action();
    @Accessor("itemInteraction") PacketGuiInteract.GuiInteractionItem siu$itemAction();
    @Accessor("extra") int siu$value();
    @Accessor("extraItem") ItemStack siu$stack();
}
