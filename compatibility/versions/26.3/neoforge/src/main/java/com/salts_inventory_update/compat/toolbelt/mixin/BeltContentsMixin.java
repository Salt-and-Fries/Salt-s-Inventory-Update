package com.salts_inventory_update.compat.toolbelt.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The menu and the radial swap packet share this wrapper in Tool Belt 2.11.0. */
@Pseudo
@Mixin(targets = "dev.gigaherz.toolbelt.common.ItemContainerWrapper", remap = false)
abstract class BeltContentsMixin {
    @Shadow @Final private List<ItemStack> cachedStacks;
    @Shadow @Final private ItemStack heldItem;

    @Unique private static boolean siu$isBelt(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("toolbelt:belt");
    }

    // A fresh belt and a belt whose last tool was removed have no CONTAINER.
    // Supply the empty view without adding a component to the inventory item.
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static ItemContainerContents siu$initialContents(ItemContainerContents contents,
            @Local(argsOnly = true) ItemStack belt) {
        return contents == null && siu$isBelt(belt) ? ItemContainerContents.EMPTY : contents;
    }

    // After checking the physical slot limit the publisher writes only when
    // index > size. Handle replacement, clearing and append at exactly size.
    // Keep the native gap expansion, trimming, serialization and belt setter.
    @Inject(method = "setItem", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0))
    private void siu$writeCell(int index, ItemStack stack, CallbackInfo ci) {
        if (!siu$isBelt(heldItem)) return;
        if (index < cachedStacks.size()) cachedStacks.set(index, stack);
        else if (index == cachedStacks.size() && !stack.isEmpty()) cachedStacks.add(stack);
    }

    // removeItem splits the live stack but then passes a pre-split copy back
    // to setItem. Pass the remaining stack through to avoid restoring the split.
    @WrapOperation(method = "removeItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;copy()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack siu$remainder(ItemStack stack, Operation<ItemStack> copy) {
        return siu$isBelt(heldItem) ? stack : copy.call(stack);
    }
}

