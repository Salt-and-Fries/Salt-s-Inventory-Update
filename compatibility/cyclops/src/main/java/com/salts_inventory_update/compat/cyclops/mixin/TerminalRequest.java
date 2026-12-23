package com.salts_inventory_update.compat.cyclops.mixin;

import net.minecraft.nbt.CompoundTag;
import org.cyclops.integratedterminals.api.terminalstorage.location.ITerminalStorageLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Serialized route and option, inspected before the publisher resolves either. */
@Pseudo
@Mixin(targets = "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientCraftingOptionDataPacketAbstract", remap = false)
public interface TerminalRequest {
    @Accessor("location") ITerminalStorageLocation<?> siu$location();
    @Accessor("locationInstance") Object siu$origin();
    @Accessor("craftingOption") CompoundTag siu$option();
    @Accessor("craftingPlan") CompoundTag siu$plan();
}
