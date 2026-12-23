package com.salts_inventory_update.compat.cyclops;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.integratedterminals.core.terminalstorage.crafting.HandlerWrappedTerminalCraftingOption;

/** Use the publisher packet's own serialization for server offer comparisons. */
public final class TerminalOptions {
    private TerminalOptions() {}

    public static CompoundTag encode(HolderLookup.Provider registries, HandlerWrappedTerminalCraftingOption<?> option) {
        return IModHelpers.get().getMinecraftHelpers().valueOutputToNbt(
                output -> HandlerWrappedTerminalCraftingOption.serialize(output, option), registries);
    }
}
