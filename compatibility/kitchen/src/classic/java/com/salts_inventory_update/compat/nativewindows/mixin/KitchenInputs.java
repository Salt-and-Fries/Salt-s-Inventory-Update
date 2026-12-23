package com.salts_inventory_update.compat.nativewindows.mixin;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** These fields are record accessors in later releases. */
@Pseudo
@Mixin(targets = {
        "net.blay09.mods.cookingforblockheads.network.message.RequestSelectionRecipesMessage",
        "net.blay09.mods.cookingforblockheads.network.message.CraftRecipeMessage"
}, remap = false)
public interface KitchenInputs {
    @Accessor("lockedInputs") List<ItemStack> siu$locked();
}
